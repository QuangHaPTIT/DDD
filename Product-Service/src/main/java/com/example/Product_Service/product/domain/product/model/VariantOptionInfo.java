package com.example.Product_Service.product.domain.product.model;

import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter
@Builder(toBuilder = true)
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class VariantOptionInfo {
    public static final String DEFAULT_OPTION_VALUE = "Default Title";

    @NotBlank
    @Size(max = 500)
    private String option1 = DEFAULT_OPTION_VALUE;

    @Size(max = 500)
    private String option2;

    @Size(max = 500)
    private String option3;
}
