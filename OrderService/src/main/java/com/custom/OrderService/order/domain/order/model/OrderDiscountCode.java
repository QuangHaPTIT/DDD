package com.custom.OrderService.order.domain.order.model;

import com.custom.OrderService.order.application.utils.BigDecimals;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

@Getter
@Entity
@NoArgsConstructor
@Table(name = "order_discounts")
public class OrderDiscountCode {
    @JsonIgnore
    @Setter(AccessLevel.PACKAGE)
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "orderId", referencedColumnName = "id")
    })
    private Order order;

    @Id
    private int id;

    @Size(max = 255)
    private String code;

    @Setter
    @NotNull
    @DecimalMin("0")
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private ValueType type;

    @JsonIgnore
    @Transient
    private BigDecimal value;

    private Boolean custom;

    public OrderDiscountCode(
            int id,
            String code,
            BigDecimal value,
            ValueType valueType,
            boolean custom
    ) {
        this.id = id;
        this.code = code;
        this.value = value;
        this.type = valueType;
        this.custom = custom;
    }

    private void preCalculate() {
        if (type == ValueType.percentage) {
            this.value = this.value.min(BigDecimals.ONE_HUND0RED);
        }
        this.amount = this.value;
    }

    public enum ValueType {
        fixed_amount,
        percentage,
        @Deprecated
        shipping_line,
        shipping
    }
}
