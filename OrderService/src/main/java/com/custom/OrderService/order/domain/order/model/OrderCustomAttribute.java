package com.custom.OrderService.order.domain.order.model;

import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@NoArgsConstructor
@Embeddable
public class OrderCustomAttribute {
    @NotBlank
    @Size(max = 250)
    private String name;

    @Size(max = 255)
    private String value;

    public OrderCustomAttribute(
            String name,
            String value
    ) {
        this.name = name;
        this.value = value;
    }

    public void updateValue(String value) {
        this.value = value;
    }
}
