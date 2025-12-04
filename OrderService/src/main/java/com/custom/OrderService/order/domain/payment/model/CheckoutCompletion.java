package com.custom.OrderService.order.domain.payment.model;

import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Getter;

import javax.validation.constraints.Size;

@Getter
@Embeddable
public class CheckoutCompletion {
    @Size(max = 128)
    private String message;

    @Enumerated(value = EnumType.STRING)
    private Status status;

    public enum Status {
        success, failure
    }
}
