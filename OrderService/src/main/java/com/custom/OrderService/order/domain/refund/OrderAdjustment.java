package com.custom.OrderService.order.domain.refund;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "order_adjustments")
public class OrderAdjustment {
    @JsonIgnore
    @Setter
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "orderId", referencedColumnName = "orderId"),
            @JoinColumn(name = "refundId", referencedColumnName = "refundId")
    })
    private Refund refund;

    @Id
    private int id;

    @NotNull
    private BigDecimal amount;

    @NotNull
    private BigDecimal taxAmount;

    @NotNull
    @Enumerated(EnumType.STRING)
    private RefundKind kind;

    public OrderAdjustment(
            int id,
            BigDecimal amount,
            BigDecimal taxAmount,
            RefundKind refundKind
    ) {
        this.id = id;
        this.amount = amount;
        this.taxAmount = taxAmount;
        this.kind = refundKind;
    }

    public enum RefundKind {
        shipping_refund,
        refund_discrepancy
    }
}
