package com.custom.OrderService.order.domain.order.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.persistence.*;
import lombok.*;

import javax.validation.Valid;

@Getter
@Entity
@Builder
@Table(name = "shipping_addresses")
@NoArgsConstructor
@AllArgsConstructor
public class ShippingAddress {

    @JsonIgnore
    @ManyToOne
    @Setter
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

    public ShippingAddress(
            int id,
            MailingAddress address
    ) {
        this.id = id;
        this.address = address;
    }
}
