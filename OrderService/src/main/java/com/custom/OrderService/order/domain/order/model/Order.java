package com.custom.OrderService.order.domain.order.model;

import com.custom.OrderService.ddd.AggregateRoot;
import com.custom.OrderService.order.domain.order.persistence.OrderIdGenerator;
import com.custom.OrderService.order.domain.refund.Refund;
import com.custom.OrderService.order.domain.refund.RefundTaxLine;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Setter(AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "orders")
public non-sealed class Order extends AggregateRoot<Order> implements ApplyEditAction {

    public static final Currency DEFAULT_CURRENCY = Currency.getInstance("VND");

    @Transient
    @JsonIgnore
    private OrderIdGenerator orderIdGenerator;

    @JsonUnwrapped
    @EmbeddedId
    @AttributeOverride(name = "storeId", column = @Column(name = "storeId"))
    @AttributeOverride(name = "id", column = @Column(name = "id"))
    private OrderId id;

    @NotNull
    private Instant createdOn;

    @NotNull
    private Instant modifiedOn;

    private Instant processedOn;

    private Instant closedOn;

    private Instant cancelledOn;

    @Enumerated(value = EnumType.STRING)
    private CancelReason cancelReason;

    @NotNull
    @Enumerated(value = EnumType.STRING)
    private OrderStatus orderStatus;

    @NotNull
    @Enumerated(value = EnumType.STRING)
    private FinancialStatus financialStatus;

    @Enumerated(value = EnumType.STRING)
    private FulfillmentStatus fulfillmentStatus;

    @Enumerated(value = EnumType.STRING)
    private ReturnStatus returnStatus;

    @Min(0)
    private int totalWeight;

    private boolean test; // Đánh dấu đơn hàng thử nghiệm

    @Size(max = 2000)
    private String note;

    @Valid
    @JsonUnwrapped
    @Embedded
    private ReferenceInfo referenceInfo;

    @Valid
    @JsonUnwrapped
    @Embedded
    private TracingInfo tracingInfo;

    @Valid
    @JsonUnwrapped
    @Embedded
    private CustomerInfo customerInfo;

    @Valid
    @JsonUnwrapped
    @Embedded
    private MoneyInfo moneyInfo;

    @Valid
    @JsonUnwrapped
    @Embedded
    private PaymentMethodInfo paymentMethodInfo;

    @Size(max = 50)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_tags", joinColumns = {
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "orderId", referencedColumnName = "id")
    })
    private List<@Valid OrderTag> tags = new ArrayList<>();

    @Size(max = 50)
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_custom_attributes", joinColumns = {
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "orderId", referencedColumnName = "id")
    })
    private List<@Valid OrderCustomAttribute> noteAttributes = new ArrayList<>();

    @NotEmpty
    @OneToMany(mappedBy = "aggRoot", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid LineItem> lineItems;

    @OneToMany(mappedBy = "aggRoot", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid ShippingLine> shippingLines;

    @Size(max = 10)
    @OneToMany(mappedBy = "order", fetch = FetchType.EAGER, cascade = CascadeType.PERSIST)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid OrderDiscountCode> discountCodes;

    @OneToMany(mappedBy = "order", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid BillingAddress> billingAddresses;

    @OneToMany(mappedBy = "order", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SUBSELECT)
    private List<ShippingAddress> shippingAddresses;

    @OneToMany(mappedBy = "aggRoot", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid CombinationLine> combinationLines;

    @OneToMany(mappedBy = "aggRoot", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid DiscountApplication> discountApplications;

    @OneToMany(mappedBy = "aggRoot", fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid Refund> refunds;

    @OneToMany(mappedBy = "aggRoot", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<RefundTaxLine> refundTaxLines = new ArrayList<>();

    private boolean taxExempt;

    private boolean taxIncluded;

    private Integer locationId;
    private Integer userId;

    public Order(
            int storeId,
            Instant processedAt,
            CustomerInfo customerInfo,
            TracingInfo tracingInfo,
            Currency currency,
            String gateway,
            String processingMethod,
            int totalWeight,
            String note,
            List<String> tagInputs,
            Map<String, String> customAttributes,
            BillingAddress billingAddress,
            ShippingAddress shippingAddress,
            List<LineItem> lineItems,
            List<ShippingLine> shippingLines,
            List<OrderDiscountCode> discountCodes,
            List<DiscountApplication> discountApplications,
            List<DiscountAllocation> discountAllocations,
            OrderIdGenerator orderIdGenerator,
            boolean taxExempt,
            boolean taxesIncluded,
            Integer userId,
            Integer locationId,
            List<CombinationLine> combinationLines
    ) {
        this.generateOrderId(storeId, orderIdGenerator);

        this.internalSetCustomerInfo(customerInfo);
        this.internalSetTracingInfo(tracingInfo);

        this.note = note;
        this.mergeTags(tagInputs);
        this.mergeCustomAttributes(customAttributes);

        this.privateSetBillingAddress(billingAddress);
        this.privateSetShippingAddress(shippingAddress);

        this.moneyInfo = MoneyInfo.builder().currency(currency).build();

        this.privateSetCombinationLines(combinationLines);
        this.privateSetLineItems(lineItems);
        this.privateSetShippingLines(shippingLines);
        this.privateSetDiscountCodes(discountCodes);

        // miễn thuế
        this.taxExempt = taxExempt;
        // đã bao gồm thuế trong giá
        this.taxIncluded = taxesIncluded;
        this.allocateDiscounts(discountApplications, discountAllocations);

        this.totalWeight = calculateTotalWeight();
        this.orderStatus = OrderStatus.open;
        this.returnStatus = ReturnStatus.no_return;
        this.paymentMethodInfo = new PaymentMethodInfo(gateway, processingMethod);

        this.calculateMoneyForInsert();

        this.initFinanceStatus();

        this.locationId = locationId;
        this.userId = userId;

        this.processedOn = processedAt;
    }

    private void initFinanceStatus() {
        if (this.moneyInfo.getTotalPrice().compareTo(BigDecimal.ZERO) == 0) {
            this.changeFinanceStatus(FinancialStatus.pair);
        } else {
            this.changeFinanceStatus(FinancialStatus.pending);
        }
    }

    private void changeFinanceStatus (FinancialStatus status) {
        if(Objects.equals(this.financialStatus, status)) return;
        this.financialStatus = status;
        this.modifiedOn = Instant.now();
    }

    private void calculateMoneyForInsert() {
        BigDecimal lineItemDiscountedTotal = this.lineItems.stream()
                .map(LineItem::getDiscountedTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal productDiscountedTotal = this.lineItems.stream()
                .map(LineItem::getProductDiscount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal orderLineItemDiscountedTotal = this.lineItems.stream()
                .map(LineItem::getOrderDiscount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalLineItemTax = this.lineItems.stream()
                .map(LineItem::getTotalTax)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalShippingPrice = BigDecimal.ZERO;
        BigDecimal shippingDiscount = BigDecimal.ZERO;
        BigDecimal totalShippingTax = BigDecimal.ZERO;

        if (CollectionUtils.isNotEmpty(shippingLines)) {
            totalShippingPrice = this.shippingLines.stream()
                    .map(ShippingLine::getPrice)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            shippingDiscount = this.shippingLines.stream()
                    .map(ShippingLine::getTotalDiscount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            totalShippingTax = this.shippingLines.stream()
                    .map(ShippingLine::getTotalShippingTax)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        BigDecimal orderCartDiscount = orderLineItemDiscountedTotal.add(shippingDiscount);
        BigDecimal totalDiscount = orderCartDiscount.add(productDiscountedTotal);

        BigDecimal totalTax = totalLineItemTax.add(totalShippingTax);

        BigDecimal totalLineItemPrice = lineItemDiscountedTotal.add(productDiscountedTotal);
        BigDecimal subtotalPrice = lineItemDiscountedTotal.subtract(orderLineItemDiscountedTotal);
        BigDecimal subtotalShippingPrice = totalShippingPrice.subtract(shippingDiscount);
        BigDecimal totalPrice = subtotalPrice.add(subtotalShippingPrice);

        if (!this.taxIncluded) {
            totalPrice = totalPrice.add(totalTax);
        }

        var moneyInfoBuilder = this.moneyInfo.toBuilder()
                .totalPrice(totalPrice)
                .subtotalPrice(subtotalPrice)
                .totalLineItemPrice(totalLineItemPrice)
                .totalShippingPrice(totalShippingPrice)
                .cartDiscountAmount(orderCartDiscount)
                .totalDiscounts(totalDiscount)
                .totalTax(totalTax)
                .currentTotalPrice(totalPrice)
                .currentSubtotalPrice(subtotalPrice)
                .currentTotalDiscounts(totalDiscount)
                .currentTotalTax(totalTax);

        moneyInfoBuilder
                .unpaidAmount(totalPrice)
                .totalOutstanding(totalPrice);

        moneyInfoBuilder
                .originalTotalPrice(totalPrice);

        this.moneyInfo = moneyInfoBuilder.build();
    }

    private int calculateTotalWeight() {
        long totalWeight = this.lineItems.stream()
                .mapToLong(line -> line.getVariantInfo().getGrams()).sum();
        return totalWeight > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) totalWeight;
    }

    /*
    Ví dụ thực tế:
    Đơn hàng có:
    LineItem 1: Áo thun (id = 101)
    LineItem 2: Quần jeans (id = 102)
    ShippingLine 1: Giao hàng nhanh (id = 201)
    DiscountAllocation sẽ có:
    Allocation cho Áo thun:

    targetType = line_item
            targetId = 101 ← ID của LineItem
    Allocation cho Quần jeans:

    targetType = line_item
            targetId = 102 ← ID của LineItem
    Allocation cho phí ship:

    targetType = shipping
            targetId = 201 ← ID của ShippingLine
    */
    private void allocateDiscounts(List<DiscountApplication> discountApplications, List<DiscountAllocation> discountAllocations) {
        if (CollectionUtils.isEmpty(discountApplications) || CollectionUtils.isEmpty(discountAllocations)) return;

        this.discountApplications = discountApplications;
        for (var application : discountAllocations) {
            application.setRootId(this.getId());
        }

        var shippingLineMap = this.shippingLineMap();
        var lineItemMap = this.lineItemMap();

        for (var allocation : discountAllocations) {
            allocation.setRootId(this.getId());
            switch (allocation.getTargetType()) {
                case line_item -> {
                    var lineItem = lineItemMap.get(allocation.getTargetId());
                    assert lineItem != null;
                    lineItem.addAllocation(allocation);
                }
                case shipping -> {
                    var shippingLine = shippingLineMap.get(allocation.getTargetId());
                    assert shippingLine != null;
                    shippingLine.addAllocation(allocation);
                }
            }
        }
    }

    private Map<Integer, LineItem> lineItemMap() {
        if (CollectionUtils.isEmpty(this.lineItems)) return Map.of();
        return this.lineItems.stream()
                .collect(Collectors.toMap(
                        LineItem::getId,
                        Function.identity()
                ));
    }

    private Map<Integer, ShippingLine> shippingLineMap() {
        if (CollectionUtils.isEmpty(this.shippingLines)) return Map.of();
        return this.shippingLines.stream()
                .collect(Collectors.toMap(
                        ShippingLine::getId,
                        Function.identity()
                ));
    }

    private void privateSetDiscountCodes(List<OrderDiscountCode> discountCodes) {
        if (CollectionUtils.isEmpty(discountCodes)) return;
        this.discountCodes = discountCodes;
        for (var discount : discountCodes) {
            discount.setOrder(this);
        }
    }

    private void privateSetShippingLines(List<ShippingLine> shippingLines) {
        if (CollectionUtils.isEmpty(shippingLines)) return;

        this.shippingLines = shippingLines;
        for (var shippingLine : shippingLines) {
            shippingLine.setOrder(this);
            if (CollectionUtils.isEmpty(shippingLine.getTaxLines()))
                continue;
            for (var tax : shippingLine.getTaxLines()) {
                tax.setRoot(this.getId());
            }
        }
    }

    // Trong order luôn phải có lineItem nếu không có trả về exception
    private void privateSetLineItems(List<LineItem> lineItems) {
        if (CollectionUtils.isEmpty(lineItems)) {
            throw new IllegalArgumentException("line_items must not be empty");
        }

        this.lineItems = lineItems;
        for (var lineItem : lineItems) {
            lineItem.setAggRoot(this);
            if (CollectionUtils.isEmpty(lineItem.getTaxLines()))
                continue;
            for (var taxLine : lineItem.getTaxLines()) {
                taxLine.setRoot(this.getId());
            }
        }
    }

    private void privateSetCombinationLines(List<CombinationLine> combinationLines) {
        this.combinationLines = combinationLines;
        for (var combinationLine : combinationLines) {
            combinationLine.setAggRoot(this);
        }
    }

    private void privateSetShippingAddress(ShippingAddress shippingAddress) {
        if (shippingAddress == null) return;
        shippingAddress.setOrder(this);
    }

    private void privateSetBillingAddress(BillingAddress billingAddress) {
        if (billingAddress == null) return;
        billingAddress.setOrder(this);
    }

    private void mergeCustomAttributes(Map<String, String> customAttributes) {
        if (customAttributes == null) return;

        if (this.noteAttributes == null) {
            this.noteAttributes = new ArrayList<>();
        }

        for (var attribute : this.noteAttributes) {
            if (customAttributes.containsKey(attribute.getName())) continue;
            this.internalRemoveAttribute(attribute);
        }
        customAttributes.forEach(this::internalAddAttribute);
    }

    private void internalAddAttribute(String name, String value) {
        var found = this.noteAttributes.stream()
                .filter(a -> StringUtils.equals(a.getName(), name))
                .findFirst().orElse(null);
        if (found != null) {
            String oldValue = found.getValue();
            if (StringUtils.equals(oldValue, value)) return;
            found.updateValue(value);
        } else {
            var attribute = new OrderCustomAttribute(name, value);
            this.noteAttributes.add(attribute);
        }
    }


    private void internalRemoveAttribute(OrderCustomAttribute attribute) {
        if (!this.noteAttributes.contains(attribute)) return;
        this.noteAttributes.remove(attribute);
        this.modifiedOn = Instant.now();
    }

    //NOTE: Chỉ update tags nếu newTags = array. Null => return
    private void mergeTags(List<String> newTags) {
        if (newTags == null) return;

        var currentTagValues = this.tags.stream().map(OrderTag::getName).toList();
        newTags = newTags.stream().sorted().toList();
        if (CollectionUtils.isEqualCollection(currentTagValues, newTags)) return;

        newTags.forEach(this::internalAddTag);
    }

    private void internalAddTag(String newTag) {
        if (this.tags.stream().anyMatch(tag -> StringUtils.equals(tag.getName(), newTag))) ;
        var tag = new OrderTag(newTag);
        this.tags.add(tag);
        this.modifiedOn = Instant.now();
    }

    private void generateOrderId(int storeId, OrderIdGenerator orderIdGenerator) {
        var id = orderIdGenerator.generateOrderId();
        this.id = new OrderId(storeId, id);
    }

    private void internalSetCustomerInfo(CustomerInfo customerInfo) {
        Objects.requireNonNull(customerInfo, "required customer info");
        this.customerInfo = customerInfo;
    }

    private void internalSetTracingInfo(TracingInfo tracingInfo) {
        Objects.requireNonNull(tracingInfo, "required tracing info");
        this.tracingInfo = tracingInfo;
    }

    @Override
    public Order order() {
        return this;
    }

    public enum ReturnStatus {
        in_process,
        no_return,
        returned
    }

    public enum FulfillmentStatus {
        fulfilled,
        partial,
        returned
    }

    public enum OrderStatus {
        open,
        close,
        cancelled
    }

    public enum CancelReason {
        customer,
        inventory,
        wrong_item,
        duplicate,
        contact,
        other
    }

    public enum FinancialStatus {
        pending,
        authorized,
        partially_paid,
        pair,
        getPartially_refunded,
        refunded,
        voided
    }

}
