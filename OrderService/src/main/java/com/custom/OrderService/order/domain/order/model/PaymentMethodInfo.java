package com.custom.OrderService.order.domain.order.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Embeddable
@NoArgsConstructor
public class PaymentMethodInfo {
    @NotBlank
    private String getWay;

    @Size(max = 250)
    private String processingMethod;

    public PaymentMethodInfo(String getWay, String processingMethod) {
        this.getWay = getWay;
        this.processingMethod = processingMethod;
    }
}
