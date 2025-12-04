package com.custom.OrderService.order.domain.refund;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "refund_line_items")
public class RefundLineItem {
    @JsonIgnore
    @Setter
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "orderId", referencedColumnName = "orderId"),
            @JoinColumn(name = "refundId", referencedColumnName = "id")
    })
    private Refund refund;

    @Id
    private int id;

    private int lineItemId;

    private int quantity;

    private Integer locationId;

    private BigDecimal price;

    private BigDecimal subtotal;

    private BigDecimal totalTax;

    private BigDecimal totalCartDiscount;

    private boolean removal;

    public enum RestockType {
        no_restock,
        cancel, // Hoàn kho khi chưa fulfill (chưa giao hàng)
        _refund // Hoàn kho khi đã fulfill (đã giao hàng)
    }
}
