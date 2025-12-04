package com.example.Product_Service.product.domain.product.model;

import com.example.Product_Service.product.application.common.StringInList;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Size;

@Getter
@Builder(toBuilder = true)
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class VariantPhysicalInfo {
    @Builder.Default
    private boolean requireShipping = true;

    private double weight = 0;

    @Builder.Default
    @Size(max = 20)
    @StringInList(array = {"kg", "lb", "oz", "g"})
    private String weighUnit = "kg";

    @Size(max = 50)
    private String unit;
}
