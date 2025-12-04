package com.example.Product_Service.product.domain.product.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import java.math.BigDecimal;

@Getter
@Builder(toBuilder = true)
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class VariantPricingInfo {
    @Builder.Default
    @DecimalMin(value = "0")
    @DecimalMax(value = "100000000000000")
    private BigDecimal price = BigDecimal.ZERO;
    @DecimalMin(value = "0")
    @DecimalMax(value = "100000000000000")
    private BigDecimal compareAtPrice; // Giá gốc/niêm yết ban đầu (trước khi giảm giá)
    private boolean taxable;
}
