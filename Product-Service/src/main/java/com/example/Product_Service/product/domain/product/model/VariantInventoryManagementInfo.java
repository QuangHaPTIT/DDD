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
public class VariantInventoryManagementInfo {
    @Builder.Default
    @StringInList(array = {"", "bizweb"}, allowBlank = true)
    @Size(max = 20)
    private String inventoryManagement = "";

    /**
     * deny: Từ chối bán khi hết hàng (mặc định)
     * continue: Cho phép bán khi hết hàng (overselling)
     */
    @Builder.Default
    @Size(max = 20)
    @StringInList(array = {"deny", "continue"})
    private String inventoryPolicy = "deny";
}
