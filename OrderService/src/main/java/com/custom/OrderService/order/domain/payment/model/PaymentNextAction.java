package com.custom.OrderService.order.domain.payment.model;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import javax.validation.constraints.Size;

@Getter
@Embeddable
public class PaymentNextAction {
    @Size(max = 255)
    private String redirectUrl;

    @Size(max = 2000)
    private String qrCode;

    @Size(max = 64)
    private String terminalId;
}
