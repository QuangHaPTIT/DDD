package com.custom.OrderService.order.domain.edit.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@NoArgsConstructor
@Table
public class AddedLineItem {

    @Setter
    @JsonIgnore
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "editingId", referencedColumnName = "id")
    })
    private OrderEdit orderEdit;

    @Id
    private UUID id;

    @Min(0)
    private Integer variantId;

    @Min(0)
    private Integer productId;

    private Integer locationId;

    @Size(max = 500)
    private String sku;

    @NotBlank
    @Size(max = 500)
    private String title;

    @Size(max = 500)
    private String variantTitle;

    private boolean taxable;
    private boolean requireShipping;
    private boolean restockable; // có thể hoàn kho không (khi refund)

    @Min(0)
    private BigDecimal editableQuantity; // Số lượng trong orderEdit (có thể thay đổi)

    @NotNull
    private BigDecimal originalUnitPrice; // Giá gốc mỗi đơn vị (không đổi)

    @NotNull
    private BigDecimal discountedUnitPrice; // Giá sau discount mỗi đơn vị(có thể thay đổi)

    @NotNull
    private BigDecimal editableSubtotal; // Tổng tiền = discountedPrice * editableQuantity

    private boolean hasStagedDiscount; // Có discount đang pending không

    @NotNull
    private Instant createdAt;
    @NotNull
    private Instant updatedAt;

    @Version
    private Integer version;

    public AddedLineItem(
            UUID id,
            Integer variantId,
            Integer productId,
            Integer locationId,
            String title,
            String variantTitle,
            boolean taxable,
            boolean requireShipping,
            boolean restockable,
            BigDecimal quantity,
            BigDecimal price
    ) {
        this.id = id;

        this.variantId = variantId;
        this.productId = productId;
        this.locationId = locationId;

        this.title = title;
        this.requireShipping = requireShipping;
        this.restockable = restockable;

        this.editableQuantity = quantity;
        this.originalUnitPrice = price;
        this.discountedUnitPrice = price;

        this.calculatePrice();

        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    private void calculatePrice() {
        this.editableSubtotal = this.discountedUnitPrice.multiply(this.editableQuantity);
    }

    public void adjustQuantity(BigDecimal quantity) {
        this.editableQuantity = quantity;
        this.calculatePrice();
        this.updatedAt = Instant.now();
    }

    public BigDecimal getTotalDiscount() {
        if (this.discountedUnitPrice.compareTo(this.originalUnitPrice) == 0) {
            return BigDecimal.ZERO;
        }
        var discountAmount = this.originalUnitPrice.subtract(discountedUnitPrice);
        return discountAmount.multiply(this.editableQuantity);
    }

    public BigDecimal removeDiscount() {
        BigDecimal prevTotalPrice = this.editableSubtotal;
        this.discountedUnitPrice = this.originalUnitPrice;
        this.calculatePrice();
        this.updatedAt = Instant.now();
        return this.editableSubtotal.subtract(prevTotalPrice);
    }


}
