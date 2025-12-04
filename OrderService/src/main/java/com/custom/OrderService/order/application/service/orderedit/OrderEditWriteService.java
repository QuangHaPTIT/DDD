package com.custom.OrderService.order.application.service.orderedit;

import com.custom.OrderService.order.application.model.orderedit.request.OrderEditRequest;
import com.custom.OrderService.order.application.service.order.OrderWriteService;
import com.custom.OrderService.order.domain.edit.model.OrderEdit;
import com.custom.OrderService.order.domain.edit.model.OrderEditId;
import com.custom.OrderService.order.domain.edit.persistence.OrderEditIdGenerator;
import com.custom.OrderService.order.domain.edit.persistence.OrderEditRepository;
import com.custom.OrderService.order.domain.order.model.*;
import com.custom.OrderService.order.domain.order.persistence.OrderRepository;
import com.custom.OrderService.order.domain.refund.OrderAdjustment;
import com.custom.OrderService.order.infrastructure.configuration.exception.ConstrainViolationException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Service
public class OrderEditWriteService {
    private final OrderEditIdGenerator orderEditIdGenerator;

    private final OrderRepository orderRepository;
    private final OrderEditRepository orderEditRepository;

    private final OrderEditContext orderEditContext;

    private final OrderWriteService orderWriteService;

    @Transactional
    public OrderEditId begin(int storeId, int orderId) {
        var order = this.findOrderById(storeId, orderId);
        var currency = order.getMoneyInfo().getCurrency();

        BigDecimal subtotalLineItemQuantity = BigDecimal.ZERO;
        BigDecimal subtotalPrice = BigDecimal.ZERO;

        BigDecimal cartDiscountAmount = BigDecimal.ZERO;

        BigDecimal shippingPrice = BigDecimal.ZERO;
        BigDecimal shippingRefundAmount = BigDecimal.ZERO;

        BigDecimal taxPrice = BigDecimal.ZERO;

        var refundedQuantityMap = new HashMap<Integer, BigDecimal>();
        // Resolve refunds - Calculate refunded
        if (CollectionUtils.isNotEmpty(order.getRefunds())) {
            for (var refund : order.getRefunds()) {
                // Lấy tất cả các refund [refundLineItem1, RefundLineItem2 ...]. refund[...]
                if (CollectionUtils.isNotEmpty(refund.getRefundLineItems())) {
                    refund.getRefundLineItems().forEach(refundLineItem -> {
                        refundedQuantityMap.merge(
                                refundLineItem.getLineItemId(),
                                BigDecimal.valueOf(refundLineItem.getQuantity()),
                                BigDecimal::add
                        );
                    });
                }
                // Tính tổng số tiền shipping đã được refund để trừ vào tổng shipping cost khi tính toán current state của order
                if (CollectionUtils.isNotEmpty(refund.getOrderAdjustments())) {
                    for (var adjustment : refund.getOrderAdjustments()) {
                        if (adjustment.getKind() == OrderAdjustment.RefundKind.shipping_refund) {
                            var refundAmount = adjustment.getAmount().add(adjustment.getTaxAmount());
                            shippingRefundAmount = shippingRefundAmount.add(refundAmount);
                        }
                    }
                }
            }
        }

        for (var shippingLine : order.getShippingLines()) {
            shippingPrice = shippingPrice.add(shippingLine.getPrice());

            for (var discount : shippingLine.getDiscountAllocations()) {
                cartDiscountAmount = cartDiscountAmount.add(discount.getAmount());
            }
        }

        for (var lineItem : order.getLineItems()) {
            var refundedQuantity = refundedQuantityMap.getOrDefault(lineItem.getId(), BigDecimal.ZERO);
            var quantityDecimal = BigDecimal.valueOf(lineItem.getQuantity());
            var effectiveQuantity = quantityDecimal.subtract(refundedQuantity);
            if (effectiveQuantity.signum() <= 0) {
                continue;
            }

            // Tính tổng các item còn lại sau khi đã trừ refund và cộng lại
            subtotalLineItemQuantity = subtotalLineItemQuantity.add(effectiveQuantity);

            // số lượng item ban đầu của lineItem khi chưa refund
            var originalQuantity = BigDecimal.valueOf(lineItem.getQuantity());

            // giá còn lại sau khi đã trừ tiền refund
            var effectivePrice = lineItem.getPrice().multiply(effectiveQuantity);
            subtotalPrice = subtotalPrice.add(effectivePrice);

            //Giảm giá trực tiếp gán vào sản phẩm (ví dụ 10% cho sản phầm A)
            BigDecimal productDiscount = BigDecimal.ZERO;
            //Giảm giá toàn giỏ (mã giảm giá toàn đơn, vận chuyển)
            BigDecimal cartDiscount = BigDecimal.ZERO;
            for (var discount : lineItem.getDiscountAllocations()) {
                if (isProductDiscount(discount, order.getDiscountApplications())) {
                    productDiscount = productDiscount.add(discount.getAmount());
                } else {
                    cartDiscount = cartDiscount.add(discount.getAmount());
                }
            }

            var effectiveProductDiscount = productDiscount.multiply(effectiveQuantity)
                    .divide(originalQuantity, currency.getDefaultFractionDigits(), RoundingMode.FLOOR);

            // Tổng tiền tạm tính của tất cả các lineItem ( lineItem (nItem)) ==> đã trừ product discount
            subtotalPrice = subtotalPrice.subtract(effectiveProductDiscount);

            var effectiveCartDiscount= cartDiscount.multiply(effectiveQuantity);

            cartDiscountAmount = cartDiscountAmount.add(effectiveCartDiscount);

            // Tính thuế nếu chưa bao gồm thuế
            if (!order.isTaxIncluded() && CollectionUtils.isNotEmpty(lineItem.getTaxLines())) {
                var lineTaxPrice = lineItem.getTaxLines().stream()
                        .map(TaxLine::getPrice)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                var effectiveTax = lineTaxPrice.multiply(effectiveQuantity)
                        .divide(originalQuantity, currency.getDefaultFractionDigits(), RoundingMode.FLOOR);
                taxPrice = taxPrice.add(effectiveTax);
            }
        }

        var totalPrice = subtotalPrice.subtract(cartDiscountAmount)
                .add(shippingPrice)
                .subtract(shippingRefundAmount)
                .add(taxPrice);

        var totalOutstanding = order.getMoneyInfo().getTotalOutstanding()
                .subtract(order.getMoneyInfo().getCurrentTotalPrice())
                .add(totalPrice);

        var orderEditId = new OrderEditId(storeId, this.orderEditIdGenerator.generateOrderEditId());

        var orderEdit = new OrderEdit(
                orderEditId,
                orderId,
                currency,
                subtotalLineItemQuantity,
                subtotalPrice,
                cartDiscountAmount,
                totalPrice,
                totalOutstanding
        );

        this.orderEditRepository.save(orderEdit);

        return orderEditId;
    }

    private boolean isProductDiscount(DiscountAllocation discount, List<DiscountApplication> discountApplications) {
        var discountApplicationIndex = discount.getApplicationIndex();
        var discountApplication = discountApplications.get(discountApplicationIndex);
        return discountApplication.getRuleType() == DiscountApplication.RuleType.product;
    }

    private Order findOrderById(int storeId, int orderId) {
        var fetchedOrder = this.orderRepository.findById(new OrderId(storeId, orderId));
        if (fetchedOrder == null) {
            throw new ConstrainViolationException("order", "order not found");
        }
        if (fetchedOrder.getClosedOn() != null) {
            throw new ConstrainViolationException(
              "base",
              "close order can't be edited"
            );
        }

        if (fetchedOrder.getCancelledOn() != null) {
            throw new ConstrainViolationException(
              "base",
              "cancelled order can't be edited"
            );
        }

        return fetchedOrder;
    }

    public List<UUID> addVariants(OrderEditId orderEditId, List<OrderEditRequest.AddVariant> requests) {
        var context = this.orderEditContext.createContext(orderEditId, requests);

        //2. Xử lí từng request
        List<UUID> lineItemIds = requests.stream()
                .map(request -> addVariants(request, context))
                .toList();
    }

    private UUID addVariant(OrderEditRequest.AddVariant request, OrderEditContext.AddVariantsContext context) {
        var editing = context.orderEdit();

        var variant = context.getVariantById(request.getVariantId());
        var product = context.getProductById(variant.getProductId());
        var location = context.getLocationById(request.getLocationId());

        var newLineItem
    }

}

