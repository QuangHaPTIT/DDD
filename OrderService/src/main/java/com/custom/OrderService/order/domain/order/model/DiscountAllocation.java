package com.custom.OrderService.order.domain.order.model;

import com.custom.OrderService.ddd.ValueObject;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "discount_allocations")
public class DiscountAllocation extends ValueObject<DiscountAllocation> {

    @Id
    private int id;

    @Min(1)
    private int storeId;

    @Min(1)
    private int orderId;

    // Số tiền giảm giá cụ thể được phân bổ cho đối tượng này
    @NotNull
    private BigDecimal amount;

    // id của đối tượng được giảm giá, ví dụ id của sản phẩm A
    private Integer targetId;

    // Loại đối tượng được giảm giá
    private TargetType targetType;

    // ID của chương trình khuyến mãi(DiscountAplication) đã tạo ra trong allocation
    private int applicationId;

    //Vị trí (index) của DiscountApplication trong danh sách khuyến mãi
    private int applicationIndex;

    private Instant createdAt;

    @Version
    private Integer version;

    public DiscountAllocation(
            int id,
            BigDecimal amount,
            int targetId,
            TargetType targetType,
            int applicationId,
            int applicationIndex
    ) {
        this.id = id;
        this.amount = amount;
        this.targetId = targetId;
        this.targetType = targetType;
        this.applicationId = applicationId;
        this.applicationIndex = applicationIndex;
    }

    public void setRootId(OrderId orderId) {
        this.storeId = orderId.getStoreId();
        this.id = orderId.getId();
    }

    public enum TargetType {
        line_item,
        shipping
    }

}
