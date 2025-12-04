package com.custom.OrderService.order.application.service.order;

import com.custom.OrderService.order.application.model.order.request.OrderCreateRequest;
import com.custom.OrderService.order.application.utils.AddressHelper;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public abstract class OrderMapper {
    public abstract AddressHelper.AddressRequest toAddressRequest(OrderCreateRequest.AddressRequest request);
}
