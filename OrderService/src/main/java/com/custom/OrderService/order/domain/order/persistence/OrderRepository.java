package com.custom.OrderService.order.domain.order.persistence;

import com.custom.OrderService.order.domain.order.model.Order;
import com.custom.OrderService.order.domain.order.model.OrderId;

public interface OrderRepository {
    void save(Order order);

    Order findById(OrderId orderId);
}
