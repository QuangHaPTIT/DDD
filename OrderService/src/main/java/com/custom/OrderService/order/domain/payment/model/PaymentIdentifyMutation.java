package com.custom.OrderService.order.domain.payment.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;

import javax.validation.constraints.NotNull;

@Embeddable
@Getter
public class PaymentIdentifyMutation {

    @NotNull
    @Enumerated(value = EnumType.STRING)
    private PaymentType type;

    private String checkoutToken;

    private Integer orderId;

    public enum PaymentType {
        checkout, order_payment
    }
}
