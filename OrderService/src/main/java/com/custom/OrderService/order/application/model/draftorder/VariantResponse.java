package com.custom.OrderService.order.application.model.draftorder;

import com.custom.OrderService.order.domain.draftorder.model.VariantType;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter
public class VariantResponse {

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Variant {
        private int id;
        private String barcode;
        private String sku;
        private BigDecimal price;
        private BigDecimal compareAtPrice;
        private String option1;
        private String option2;
        private String option3;
        private boolean taxable;
        private String inventoryManagement;
        private boolean requiresShipping;
        private double weight;
        private String weightUnit;
        private Integer imageId;
        private int position;
        private String title;
        private int grams;
        private int productId;
        private Instant createdOn;
        private Instant modifiedOn;
        private Integer inventoryItemId;
        private String status;

        @Builder.Default
        private VariantType type = VariantType.normal;
        private String unit;
    }
}
