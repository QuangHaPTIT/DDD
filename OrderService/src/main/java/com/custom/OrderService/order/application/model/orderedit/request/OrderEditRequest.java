package com.custom.OrderService.order.application.model.orderedit.request;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public final class OrderEditRequest {
    @Getter
    @Setter
    public static class AddVariants {
        @NotEmpty
        @Size(max = 20)
        private List<AddVariant> addVariants;
    }

    @Getter
    @Setter
    public static class AddVariant {
        private int variantId;

        private BigDecimal quantity;

        @Min(0)
        private Integer locationId;

        private boolean allowDuplicate = true;
    }

    @Getter
    @Setter
    public static class AddCustomItem {
        @NotBlank
        @Size(max = 500)
        private String title;

        @NotNull
        @Min(0)
        private BigDecimal price;

        @Positive
        private BigDecimal quantity;

        @Min(0)
        private Integer locationId;

        private boolean requireShipping;

        private boolean taxable = true;
    }

    @Getter
    @Setter
    public static class SetItemQuantity {
        @NotBlank
        @Size(max = 36)
        private String lineItemId;

        @PositiveOrZero
        private BigDecimal quantity;

        private boolean restock;
    }

    @Getter
    @Setter
    public static class SetItemDiscount {
        @NotNull
        private UUID lineItemId;

        @Size(max = 255)
        private String description;

        @Min(0)
        private BigDecimal fixedValue;

        @Min(0)
        @Max(100)
        private BigDecimal percentValue;
    }

    @Getter
    @Setter
    public static class Commit {

    }
}
