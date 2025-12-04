package com.custom.OrderService.order.infrastructure.data.dao;

import com.custom.OrderService.order.infrastructure.data.dto.ProductDto;
import com.custom.OrderService.order.infrastructure.data.dto.VariantDto;

import java.util.List;

public interface ProductDao {
    List<ProductDto> findProductByListId(int storeId, List<Integer> productIds);

    List<VariantDto> findVariantByListId(int storeId, List<Integer> variantIds);
}
