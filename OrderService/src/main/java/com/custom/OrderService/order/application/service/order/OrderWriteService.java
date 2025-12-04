package com.custom.OrderService.order.application.service.order;

import com.custom.OrderService.order.application.common.SupportedCurrencies;
import com.custom.OrderService.order.application.model.order.request.CustomAttributeRequest;
import com.custom.OrderService.order.application.model.order.request.OrderCreateRequest;
import com.custom.OrderService.order.application.utils.AddressHelper;
import com.custom.OrderService.order.application.utils.BigDecimals;
import com.custom.OrderService.order.application.utils.NumberUtils;
import com.custom.OrderService.order.domain.order.model.*;
import com.custom.OrderService.order.domain.order.persistence.OrderIdGenerator;
import com.custom.OrderService.order.domain.order.persistence.OrderRepository;
import com.custom.OrderService.order.domain.payment.persistence.PaymentRepository;
import com.custom.OrderService.order.domain.transaction.persistence.TransactionRepository;
import com.custom.OrderService.order.infrastructure.configuration.exception.ConstrainViolationException;
import com.custom.OrderService.order.infrastructure.configuration.exception.UserError;
import com.custom.OrderService.order.infrastructure.data.dao.OrderDao;
import com.custom.OrderService.order.infrastructure.data.dao.ProductDao;
import com.custom.OrderService.order.infrastructure.data.dao.StoreDao;
import com.custom.OrderService.order.infrastructure.data.dto.StoreDto;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.channels.Channel;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderWriteService {

    private final OrderIdGenerator orderIdGenerator;

    private final StoreDao storeDao;
    private final OrderDao orderDao;
    private final ProductDao productDao;

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final TransactionRepository transactionRepository;

    private final OrderMapper orderMapper;


    public OrderId createOrder(int storeId, OrderCreateRequest orderRequest) {

        //TODO: requireNonNull authorDetail

        var store = findStoreById(storeId);

        var currency = this.resolveCurrency(orderRequest.getCurrency(), store);

        var sourceInfo = mapSource(orderRequest.getSource(), orderRequest.getSourceName());
        var reference = buildReference(storeId, orderRequest);
        var trackingInfo = buildTrackingInfo(sourceInfo, orderRequest, reference);
        var appChannelPair = buildAppAndChannel(storeId, sourceInfo.getLeft(), sourceInfo.getRight(), orderRequest, "ANT_01");

        validateTaxLineRequest(orderRequest, currency);

        //resolve customer
        var customerContextRequest = resolveCustomer(storeId, orderRequest);
        var customerInfo = new CustomerInfo(
                StringUtils.firstNonBlank(
                        orderRequest.getEmail(),
                        customerContextRequest.getEmail()
                ),
                StringUtils.firstNonBlank(
                        orderRequest.getPhone(),
                        customerContextRequest.getPhone()
                ),
                customerContextRequest.getCustomerId(),
                customerContextRequest.isAcceptsMarketing()
        );

        var customerAttributes = buildCustomerAttributes(orderRequest.getNoteAttributes());

        var address = buildAddress(orderRequest.getBillingAddress(), orderRequest.getShippingAddress());

        var combination = buildCombinationLines(orderRequest);

        var shippingLine = buildShippingLines(orderRequest.getShippingLines());

        var discountCodes = buildOrderDiscountCodes();
        return null;
    }

    private List<ShippingLine> buildShippingLines(List<OrderCreateRequest.ShippingLineRequest> shippingLineRequests) {
        if (CollectionUtils.isEmpty(shippingLineRequests)) {
            return List.of();
        }

        var shippingLineIds = orderIdGenerator.generateShippingLineIds(shippingLineRequests.size());
        return shippingLineRequests.stream()
                .map((request -> buildShippingLine(request, shippingLineIds.removeFirst())))
                .toList();
    }

    private ShippingLine buildShippingLine(OrderCreateRequest.ShippingLineRequest request, int id) {
        var shippingLine = new ShippingLine(
                id,
                request.getTitle(),
                request.getCode(),
                request.getSource(),
                request.getPrice()
        );

        if (CollectionUtils.isNotEmpty(request.getTaxLines())) {
            var taxLineIds = orderIdGenerator.generateTaxLineIds(request.getTaxLines().size());
            var taxLines = request.getTaxLines().stream()
                    .map(taxLineRequest ->
                            new TaxLine(
                                    taxLineIds.removeFirst(),
                                    taxLineRequest.getTitle(),
                                    taxLineRequest.getPrice(),
                                    taxLineRequest.getRate(),
                                    id,
                                    TaxLine.TargetType.shipping,
                                    0
                            ))
                    .toList();
            shippingLine.setTaxLines(taxLines);
        }

        return shippingLine;
    }

    private List<CombinationLine> buildCombinationLines(OrderCreateRequest request) {
        if (CollectionUtils.isEmpty(request.getCombinationLines())) {
            return List.of();
        }

        var ids = this.orderIdGenerator.generateCombinationLineIds(request.getCombinationLines().size());

        return request.getCombinationLines().stream()
                .map(lineRequest ->
                        new CombinationLine(
                                ids.removeFirst(),
                                lineRequest.getVariantId(),
                                lineRequest.getProductId(),
                                lineRequest.getPrice(),
                                lineRequest.getQuantity(),
                                lineRequest.getTitle(),
                                lineRequest.getVariantTitle(),
                                lineRequest.getSku(),
                                lineRequest.getVendor(),
                                lineRequest.getUnit(),
                                lineRequest.getItemUnit(),
                                lineRequest.getType()
                        )
                )
                .toList();
    }

    private Pair<BillingAddress, ShippingAddress> buildAddress(OrderCreateRequest.AddressRequest billingAddressRequest,
                                                               OrderCreateRequest.AddressRequest shippingAddressRequest) {
        BillingAddress billingAddress = null;
        ShippingAddress shippingAddress = null;

        if (billingAddressRequest != null) {
            var billingAddressId = orderIdGenerator.generateBillingAddressId();
            billingAddress = new BillingAddress(billingAddressId, resolveAddress(billingAddressRequest));
        }

        if (shippingAddressRequest != null) {
            var shippingAddressId = orderIdGenerator.generateShippingAddressId();
            shippingAddress = new ShippingAddress(shippingAddressId, resolveAddress(shippingAddressRequest));
        }

        return Pair.of(billingAddress, shippingAddress);
    }

    private MailingAddress resolveAddress(OrderCreateRequest.AddressRequest address) {
        var names = extractFullName(address); //Get (firstName, lastName) from address
        var area = AddressHelper.resolve(this.orderMapper.toAddressRequest(address));

        return new MailingAddress(
                names.getLeft(),
                names.getRight(),
                address.getPhone(),
                address.getAddress1(),
                address.getAddress2(),
                address.getCompany(),
                area.getCountry(),
                area.getProvince(),
                area.getDistrict(),
                area.getWard()
        );
    }

    private Pair<String, String> extractFullName(OrderCreateRequest.AddressRequest address) {
        if (StringUtils.isNotBlank(address.getName())) {
            return AddressHelper.beakIntoStructureName(address.getName());
        }

        return Pair.of(address.getFirstName(), address.getLastName());
    }

    private Map<String, String> buildCustomerAttributes(List<CustomAttributeRequest> noteAttributes) {
        if (CollectionUtils.isEmpty(noteAttributes)) return Map.of();
        return noteAttributes.stream()
                .filter(attribute -> StringUtils.isNotBlank(attribute.getName()))
                .collect(Collectors.toMap(
                        CustomAttributeRequest::getName,
                        CustomAttributeRequest::getValue,
                        (first, second) -> second
                ));
    }

    private CustomerContextRequest resolveCustomer(int storeId, OrderCreateRequest request) {
        log.info("Resolving customer for storeId: {}, request: {}", storeId, request);

        var context = new CustomerContextRequest();
        // Nếu request không truyền bất kì thông tin nào email, phone, customer => trả về null;
        if (StringUtils.isBlank(request.getEmail())
                && StringUtils.isBlank(request.getPhone())
                && (request.getCustomer() == null || request.getCustomer().isEmpty())
        ) {
            return context;
        }

        context.setEmail(request.getEmail());
        context.setPhone(request.getPhone());

        var reqCustomer = request.getCustomer();
        if (reqCustomer != null && reqCustomer.getId() > 0) {
            if (StringUtils.isNotBlank(reqCustomer.getEmail())) {
                context.setEmail(reqCustomer.getEmail());
            }
            if (StringUtils.isNotBlank(reqCustomer.getPhone())) {
                context.setPhone(reqCustomer.getPhone());
            }
        }


    }

    private void validateTaxLineRequest(OrderCreateRequest orderRequest, Currency currency) {
        var isOrderHasTaxLine = CollectionUtils.isNotEmpty(orderRequest.getTaxLines());
        var isLineItemHasTaxLine = orderRequest.getLineItems().stream()
                .anyMatch(line -> CollectionUtils.isNotEmpty(line.getTaxLines()));

        //Truyền cả taxLines vào trong order và lineItem => lỗi
        if (isOrderHasTaxLine && isLineItemHasTaxLine) {
            throw new ConstrainViolationException(UserError.builder()
                    .code("invalid")
                    .fields(List.of("order_tax_lines", "line_item_tax_line"))
                    .message("Must fill taxLines in Order or in ")
                    .build());
        }
        // shippingTaxLines
        if (CollectionUtils.isNotEmpty(orderRequest.getShippingLines())) {
            for (var shippingLine : orderRequest.getShippingLines()) {
                if (CollectionUtils.isEmpty(shippingLine.getTaxLines())) continue;
                var mergedTaxLines = this.mergeTaxLines(shippingLine.getTaxLines(), currency);
                shippingLine.setTaxLines(mergedTaxLines);
            }
        }

        // Gộp taxLines
        // Order
        if (isOrderHasTaxLine) {
            var validTaxLines = mergeTaxLines(orderRequest.getTaxLines(), currency);
            orderRequest.setTaxLines(validTaxLines);
        }
        //LineItem
        if (isLineItemHasTaxLine) {
            for (var lineItem : orderRequest.getLineItems()) {
                if (CollectionUtils.isEmpty(lineItem.getTaxLines())) continue;
                var mergedTaxLines = mergeTaxLines(lineItem.getTaxLines(), currency);
                lineItem.setTaxLines(mergedTaxLines);
            }
        }
    }

    private List<OrderCreateRequest.TaxLineRequest> mergeTaxLines(List<OrderCreateRequest.TaxLineRequest> taxLines, Currency currency) {
        Map<String, OrderCreateRequest.TaxLineRequest> mergedTaxLines = new HashMap<>();
        taxLines.forEach(taxLine -> {
            String taxLineKey = taxLine.getTitle() + "_" + taxLine.getRate();
            mergedTaxLines.compute(taxLineKey, (k, v) -> v == null ? taxLine : v.addPrice(taxLine.getPrice());
        });
        return mergedTaxLines.values().stream()
                .peek(taxLine -> {
                    //NOTE: Làm tròn lại price sau merge
                    taxLine.setPrice(taxLine.getPrice().setScale(currency.getDefaultFractionDigits(), RoundingMode.UP));
                })
                .toList();

    }

    /*
     * Tính giảm giá của đơn hàng
     */
    private List<OrderDiscountCode> buildOrderDiscountCodes(
            List<OrderCreateRequest.DiscountCodeRequest> discountCodeRequests,
            BigDecimal totalDiscounts,
            List<LineItem> lineItems,
            List<ShippingLine> shippingLines,
            Currency currency
    ) {
        var totalLineItemPrice = lineItems.stream().map(LineItem::getDiscountedTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        var totalShippingPrice = shippingLines.stream().map(ShippingLine::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);

        /*
         * Sẽ có 2 giá trị để dựa vào tính toán
         * - discountCodeRequests
         * - totalDiscounts
         * */

        /*
         * Nếu discountCodeRequests empty => dựa vào totalDiscounts => chỉ áp dụng cho lineItems
         * - Tính toán amount sau
         * */

        if (CollectionUtils.isEmpty(discountCodeRequests)) {
            if (!NumberUtils.isPositive(totalDiscounts)) {
                return List.of();
            }
            var discountCodeId = this.orderIdGenerator.generateDiscountCodeId();
            var discountValue = totalDiscounts.min(totalLineItemPrice)
                    .setScale(currency.getDefaultFractionDigits(), RoundingMode.UP);
            var discountCode = new OrderDiscountCode(
                    discountCodeId,
                    "Custom discountCode",
                    discountValue,
                    OrderDiscountCode.ValueType.fixed_amount,
                    true
            );
            return List.of(discountCode);
        }

        //NOTE: nếu như có discountCodeRequests => Thì xử lí 1 discountCode, tính toán sẽ theo discountCode
        var discountCodeRequest = discountCodeRequests.get(0);
        if (discountCodeRequest.getAmount() == null || StringUtils.isBlank(discountCodeRequest.getCode())) {
            log.warn("Discount code invalid {}", discountCodeRequest);
            return List.of();
        }
        if (discountCodeRequest.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new ConstrainViolationException(
                    "discount_code",
                    "must be greater than or equal to 0"
            );
        }
        if (discountCodeRequest.getType() == null) {
            log.warn("require discount code type");
            discountCodeRequest.setType(OrderDiscountCode.ValueType.fixed_amount);
        }

        var discountCodeId = this.orderIdGenerator.generateDiscountCodeId();
        var discountCode = switch (discountCodeRequest.getType()) {
            case fixed_amount -> {
                var discountValue = discountCodeRequest.getAmount().min(totalLineItemPrice)
                        .setScale(currency.getDefaultFractionDigits(), RoundingMode.UP);
                yield new OrderDiscountCode(
                        discountCodeId,
                        discountCodeRequest.getCode(),
                        discountValue,
                        OrderDiscountCode.ValueType.fixed_amount,
                        true
                );
            }
            case percentage -> {
                var discountValue = discountCodeRequest.getAmount().min(BigDecimals.ONE_HUND0RED);
                yield new OrderDiscountCode(
                        discountCodeId,
                        discountCodeRequest.getCode(),
                        discountValue,
                        OrderDiscountCode.ValueType.percentage,
                        true
                );
            }
            case shipping_line, shipping -> {
                //NOTE: Tính theo fixedValue, áp dụng cho shipping
                var shippingDiscountValue = discountCodeRequest.getAmount().min(totalDiscounts)
                        .setScale(currency.getDefaultFractionDigits(), RoundingMode.UP);
                yield new OrderDiscountCode(
                        discountCodeId,
                        discountCodeRequest.getCode(),
                        shippingDiscountValue,
                        discountCodeRequest.getType(),
                        true
                );
            }
        };
        var discount = List.of(discountCode);
        this.reCalculateDiscountCodes(discount, lineItems, shippingLines, currency);
        return discount;
    }

    private void reCalculateDiscountCodes(
            List<OrderDiscountCode> discounts,
            List<LineItem> lineItems,
            List<ShippingLine> shippingLines,
            Currency currency
    ) {
        // Recalculate fill amount to discount
        if (CollectionUtils.isEmpty(discounts)) return;
        var discountNullAmount = discounts.stream()
                .filter(discount -> discount.getAmount() == null)
                .toList();
        if (CollectionUtils.isNotEmpty(discountNullAmount)) {
            var totalLineItemPrice = lineItems.stream().map(LineItem::getDiscountedTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            for (var discountCode : discountNullAmount) {
                switch (discountCode.getType()) {
                    case shipping, shipping_line -> {
                        var totalShippingPrice = CollectionUtils.isEmpty(shippingLines)
                                ? BigDecimal.ZERO
                                : shippingLines.stream().map(ShippingLine::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);
                        var discountValue = discountCode.getValue();
                        BigDecimal discountAmount = calculateShippingDiscountAmount(discountValue, totalShippingPrice, currency);
                    }
                    case fixed_amount -> {
                        var discountAmount = discountCode.getValue().min(totalLineItemPrice)
                                .setScale(currency.getDefaultFractionDigits(), RoundingMode.UP);
                        discountCode.setAmount(discountAmount);
                    }
                    case percentage -> {
                        var discountAmount = discountCode.getValue().multiply(totalLineItemPrice)
                                .divide(BigDecimals.ONE_HUND0RED, currency.getDefaultFractionDigits(), RoundingMode.UP);
                        discountCode.setAmount(discountAmount);
                    }
                }
            }
        }
    }

    private BigDecimal calculateShippingDiscountAmount(BigDecimal discountValue, BigDecimal totalShippingPrice, Currency currency) {
        BigDecimal discountAmount;
        if (discountValue.compareTo(BigDecimals.ONE_HUND0RED) <= 0) {
            discountAmount = discountValue.multiply(totalShippingPrice)
                    .divide(BigDecimals.ONE_HUND0RED, currency.getDefaultFractionDigits(), RoundingMode.UP);
        } else {
            discountAmount = discountValue.min(totalShippingPrice)
                    .setScale(currency.getDefaultFractionDigits(), RoundingMode.UP);
        }
        return discountAmount;
    }

    private Pair<App, Channel> buildAppAndChannel(int storeId, String source, String sourceName, OrderCreateRequest orderRequest, String apiKey) {


        var isDraftOrder = "bizweb_draft_order".equals(source);

        var isApp = apiKey != null && !isDraftOrder;

        var isCheckout = !isApp && "checkout".equals(source);
        var isOldCheckout = isCheckout && sourceName.equals("web");

        if (!isApp && !isCheckout && !isDraftOrder) {
            return Pair.of(null, null);
        }

        String finalClientId;
        //Resolve clientId;

        return null;

    }

    private TracingInfo buildTrackingInfo(Pair<String, String> sourceInfo, OrderCreateRequest orderRequest, String reference) {

        String source = sourceInfo.getKey();
        String sourceName = sourceInfo.getValue();
        String clientId = StringUtils.EMPTY;
        if (!orderRequest.isFromDraftOrder() && StringUtils.isNotBlank(clientId)) {
            if (log.isDebugEnabled()) {
                log.debug("GET FROM appConfig");
            }
        }

        return TracingInfo.builder()
                .source(source)
                .sourceName(sourceName)
                .cartToken(orderRequest.getCartToken())
                .checkoutToken(orderRequest.getCheckoutToken())
                .landingSite(orderRequest.getLandingSite())
                .landingSiteRef(orderRequest.getLadingSiteRef())
                .referringSite(orderRequest.getReferringSite())
                .reference(reference)
                .build();
    }

    private String buildReference(int storeId, OrderCreateRequest orderRequest) {
        var reference = orderRequest.getReference();
        if (StringUtils.isNotBlank(reference)) {
            var orderReference = this.orderDao.getByReference(storeId, reference);

            if (orderReference != null) {
                if (log.isDebugEnabled()) {
                    log.debug("Order reference already exists with reference = {}", reference);
                }
                reference = UUID.randomUUID().toString().replace("-", "");
            }
        }
        return reference;
    }

    private Pair<String, String> mapSource(String source, String sourceName) {
        var clientId = StringUtils.EMPTY;

        if (StringUtils.isBlank(sourceName)) {
            return Pair.of(clientId, sourceName);
        } else if (StringUtils.isBlank(source)) {
            return Pair.of(clientId, source);
        }
        return Pair.of(source, sourceName);
    }

    private Currency resolveCurrency(String currencyRequest, StoreDto store) {
        if (StringUtils.isNotEmpty(currencyRequest)) {
            if (!Order.DEFAULT_CURRENCY.getCurrencyCode().equals(currencyRequest)) {
                if (checkSupportedCurrency(currencyRequest)) {
                    return Currency.getInstance(currencyRequest);
                }

            }
            return Order.DEFAULT_CURRENCY;
        }
        return StringUtils.isEmpty(store.getCurrency())
                ? Order.DEFAULT_CURRENCY
                : Currency.getInstance(store.getCurrency());
    }

    private boolean checkSupportedCurrency(String currencyCode) {
        var currency = SupportedCurrencies.getCurrency(currencyCode);
        if (currency != null) return true;
        throw new ConstrainViolationException("currency", "currency is not supported");
    }

    private StoreDto findStoreById(int storeId) {
        var store = storeDao.getStoreById(storeId);
        if (store != null) return store;
        throw new ConstrainViolationException("store", "store nit found by id = " + storeId);
    }

    @Getter
    @Setter
    private static class CustomerContextRequest {
        private String email;
        private String phone;
        private Integer customerId;
        private boolean acceptsMarketing;
        private boolean firstTimeCustomer;
    }
}
