package com.custom.OrderService.order.domain.edit.persistence;

import com.custom.OrderService.order.domain.edit.model.OrderEdit;
import com.custom.OrderService.order.domain.edit.model.OrderEditId;
import com.custom.OrderService.order.domain.order.model.Order;

public interface OrderEditRepository {
    void save(OrderEdit orderEdit);

    OrderEdit findById(OrderEditId orderEditId);
}
