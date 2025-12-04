package com.custom.OrderService.order.domain.edit.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class OrderEditId {
    private int storeId;
    private int id;
}
