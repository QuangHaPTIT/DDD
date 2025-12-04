package com.custom.OrderService.order.application.model.order.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Size;

@Getter
@Setter
public class CustomAttributeRequest {
    private @Size(max = 50) String name;
    private @Size(max = 50) String value;
}
