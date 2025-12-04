package com.custom.OrderService.order.domain.edit.model;

import com.custom.OrderService.order.domain.order.model.DiscountApplication;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@NoArgsConstructor
@Table(name = "order_edit_discount_applications")
public class AddedDiscountApplication {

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

    private String description;

    @NotNull
    @Min(0)
    private BigDecimal value;

    @NotNull
    @Enumerated(value = EnumType.STRING)
    private DiscountApplication.ValueType valueType;

    @NotNull
    @Enumerated(value = EnumType.STRING)
    private DiscountApplication.TargetType targetType;

    @NotNull
    private Instant updatedAt;

    @Version
    private Instant version;

    public AddedDiscountApplication(
            UUID id,
            String description,
            BigDecimal value,
            DiscountApplication.ValueType type
    ) {
        this.id = id;
        this.description = description;
        this.value = value;
        this.targetType = DiscountApplication.TargetType.line_item;
    }

    public void update(String description, BigDecimal amount, DiscountApplication.ValueType type) {
        this.description = description;
        this.value = amount;
        this.valueType = type;
        this.updatedAt = Instant.now();
    }
}
