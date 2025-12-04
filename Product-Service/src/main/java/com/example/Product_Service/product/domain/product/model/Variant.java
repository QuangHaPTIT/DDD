package com.example.Product_Service.product.domain.product.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Entity
@NoArgsConstructor
@Table(name = "variants")
public class Variant {

    @JsonIgnore
    @Setter
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "productId", referencedColumnName = "id")
    })
    private Product aggRoot;

    @Id
    private int id;

    private int inventoryItemId;

    @Enumerated(EnumType.STRING)
    private VariantType type;

    @Enumerated
    @JsonUnwrapped
    @Valid
    private VariantIdentityInfo identityInfo;

    @Enumerated
    @JsonUnwrapped
    @Valid
    private VariantPricingInfo pricingInfo;

    @Enumerated
    @JsonUnwrapped
    @Valid
    private VariantOptionInfo optionInfo;

    @NotBlank
    @Size(max = 1500)
    private String title = VariantOptionInfo.DEFAULT_OPTION_VALUE;

    @JsonUnwrapped
    @Embedded
    @Valid
    private VariantInventoryManagementInfo inventoryManagementInfo;

    private int inventoryQuantity;

    @JsonUnwrapped
    @Embedded
    @Valid
    private VariantPhysicalInfo physicalInfo;

    private Integer imageId;

    public Variant(
        int id,
        int inventoryItemId,
        VariantOptionInfo optionInfo,
        VariantIdentityInfo identityInfo,
        VariantIdentityInfo pricingInfo,
        VariantInventoryManagementInfo inventoryManagementInfo,
        VariantPhysicalInfo physicalInfo,
        int inventoryQuantity,
        Integer imageId
    ) {
        this.id = id;
        this.inventoryItemId = inventoryItemId;
        this.optionInfo = optionInfo;
        this.identityInfo = identityInfo;
    }

    public enum VariantType {
        normal, combo, packsize
    }
}
