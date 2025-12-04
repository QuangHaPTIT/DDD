package com.custom.OrderService.order.domain.order.model;

import com.custom.OrderService.ddd.ValueObject;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Currency;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class MoneyInfo extends ValueObject<MoneyInfo> {
    //Tổng tiền cuối cũng của đơn hàng(đã tính giảm giá, thuế, phí ship...)
    @NotNull
    private BigDecimal totalPrice;

    //Tổng tiền hàng(chưa tính phí ship, thuế, vv) sau khi đã trừ giảm giá cấp đơn hàng
    @NotNull
    private BigDecimal subtotalPrice;

    // Tổng tiền của tất cả sản phầm (LineItem) sau giảm giá sản phẩm, chưa trừ giảm giá đơn hàng, chưa cộng phí ship
    @NotNull
    private BigDecimal totalLineItemPrice;

    // Tổng tiền gốc của đơn hàng(chưa giảm giá, chưa thuế, chưa phí ship)
    @Builder.Default
    private BigDecimal originalTotalPrice = BigDecimal.ZERO;

    // Tổng tiền giảm giá áp dụng cho toàn bộ đơn hàng( giảm giá cấp đơn hàng, không tính giảm giá từng sản phầm)
    @Builder.Default
    private BigDecimal cartDiscountAmount = BigDecimal.ZERO;

    // Tổng các khoản giảm giá(bao gồm giảm giá sản phẩm, giảm giá đơn hàng, giảm giá phí ship)
    @Builder.Default
    private BigDecimal totalDiscounts = BigDecimal.ZERO;

    //Tổng phí vận chuyển(trước khi giảm giá phí ship)
    @Builder.Default
    private BigDecimal totalShippingPrice = BigDecimal.ZERO;

    //Tổng thuế của đơn hàng(bao gồm thuế sản phẩm và thuế phí ship)
    @Builder.Default
    private BigDecimal totalTax = BigDecimal.ZERO;

    //Tổng tiền hiện tại của đơn hàng (sau khi có hoàn tiền, điều chỉnh).
    @Builder.Default
    private BigDecimal currentTotalPrice = BigDecimal.ZERO;

    //Tổng tiền hàng hiện tại (sau hoàn tiền, điều chỉnh).
    @Builder.Default
    private BigDecimal currentSubtotalPrice = BigDecimal.ZERO;

    //Tổng giảm giá hiện tại (sau hoàn tiền, điều chỉnh).
    @Builder.Default
    private BigDecimal currentTotalDiscounts = BigDecimal.ZERO;

    //Tổng giảm giá cấp đơn hàng hiện tại.
    @Builder.Default
    private BigDecimal currentCartDiscountAmount = BigDecimal.ZERO;

    //Tổng thuế hiện tại (sau hoàn tiền, điều chỉnh).
    @Builder.Default
    private BigDecimal currentTotalTax = BigDecimal.ZERO;

    // Tổng số tiền còn lại phải thanh toán( chưa trả )
    @Builder.Default
    private BigDecimal totalOutstanding = BigDecimal.ZERO;

    //Số tiền chưa thanh toán(còn nợ)
    @Builder.Default
    private BigDecimal unpaidAmount = BigDecimal.ZERO;

    //Tổng số tiền đã hoàn lại cho khách
    @Builder.Default
    private BigDecimal totalRefunded = BigDecimal.ZERO;

    //Tổng số tiền đã nhận từ khách
    @Builder.Default
    private BigDecimal totalReceived = BigDecimal.ZERO;

    //Số tiền thực nhận(sau khi trừ hoàn tiền, phí vv)
    @Builder.Default
    private BigDecimal netPayment = BigDecimal.ZERO;

    private @NotNull Currency currency;
}
