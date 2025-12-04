package com.custom.OrderService.order.domain.order.model;

public sealed interface ApplyEditAction permits Order{
    Order order();

}
