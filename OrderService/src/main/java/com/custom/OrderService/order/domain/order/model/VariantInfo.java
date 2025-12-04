package com.custom.OrderService.order.domain.order.model;

import jakarta.persistence.Embeddable;
import lombok.*;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Setter
@Embeddable
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VariantInfo {
    private Integer variantId;
    private Integer productId;
    private boolean productExists;

    private @NotBlank @Size(max = 2000) String name;
    private @NotBlank @Size(max = 500) String title;
    private @Size(max = 1500) String variantTitle;
    private @Size(max = 255) String vendor;
    private @Size(max = 50) String sku;

    private @Min(0) int grams;
    private boolean requireShipping;

    private String inventoryManagement;
    private boolean restockAble;

    private Integer inventoryItemId;
    private @Size(max = 50) String unit;

}
