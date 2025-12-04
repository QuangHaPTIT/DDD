package com.custom.OrderService.order.infrastructure.data.dao;

import com.custom.OrderService.order.infrastructure.data.dto.StoreDto;

public interface StoreDao {
    default StoreDto getStoreById(int storeId) {
        return StoreDto.builder()
                .build();
    }
}
