package com.custom.OrderService.order.domain.order.model;

import com.custom.OrderService.ddd.ValueObject;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Setter
@Embeddable
public class ReferenceInfo extends ValueObject<ReferenceInfo> {
    @Min(1)
    private int number;

    @Min(1)
    private int orderNumber;

    @NotBlank
    @Size(max = 50)
    private String name;

    @NotBlank
    @Size(max = 32)
    private String token;
}
