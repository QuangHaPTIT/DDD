package com.custom.OrderService.order.domain.order.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.persistence.*;
import lombok.*;

import javax.validation.Valid;

@Getter
@Setter
@Builder
@Table(name = "billing_addresses")
@NoArgsConstructor
@AllArgsConstructor
public class BillingAddress {

    @Setter
    @JsonIgnore
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "orderId", referencedColumnName = "id")
    })
    private Order order;

    @Id
    private int id;

    @JsonUnwrapped
    @Valid
    @Embedded
    private MailingAddress address;

    public BillingAddress(
        int id,
        MailingAddress address
    ) {
        this.id = id;
        this.address = address;
    }

}
