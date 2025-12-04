package com.custom.OrderService.order.domain.payment.model;

import jakarta.persistence.Embeddable;
import lombok.Getter;

import javax.validation.constraints.Size;

@Getter
@Embeddable
public class ReceiverInfo {
    //NOTE: số tài khoản ngân hàng
    @Size(max = 64)
    private String accountNumber;

    @Size(max = 255)
    private String description;

    //NOTE: tên tài khoản
    @Size(max = 128)
    private String accountName;
}
