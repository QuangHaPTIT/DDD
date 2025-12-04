package com.custom.OrderService.order.domain.draftorder.model;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DraftAppliedDiscount {
    private String title;
    private String description;
    private BigDecimal value;

    private ValueType valueType;
    private BigDecimal amount;
    private boolean custom;



    public enum ValueType {
        fixed_amount, percentage
    }
}
