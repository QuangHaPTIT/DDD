package com.custom.OrderService.order.domain.draftorder.model;

import lombok.Builder;
import lombok.Getter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

@Getter
@Builder
public class DraftDiscountApplication {
    private @Min(0) int index;
    private @Size(max = 255) String code;
    private @Size(max = 255) String title;
    private @Size(max = 255) String description;

    private @NotNull BigDecimal value;
    private BigDecimal maxValue;
    private BigDecimal amount;



}
