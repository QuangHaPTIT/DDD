package com.custom.OrderService.order.infrastructure.data.dao;

import com.custom.OrderService.order.infrastructure.data.dto.OrderDto;

public interface OrderDao {
    OrderDto getByReference(int storeId, String reference);

    OrderDto getById(int storeId, int id);

}
