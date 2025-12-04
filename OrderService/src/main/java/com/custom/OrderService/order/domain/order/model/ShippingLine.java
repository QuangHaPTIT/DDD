package com.custom.OrderService.order.domain.order.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.hibernate.annotations.SQLRestriction;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Entity
@Table(name = "shipping_lines")
@NoArgsConstructor
public class ShippingLine {

    @JsonIgnore
    @ManyToOne
    @Setter
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "orderId", referencedColumnName = "id")
    })
    private Order order;

    @Id
    private int id;

    @NotBlank
    @Size
    private String code;

    @NotBlank
    @Size(max = 150)
    private String title;

    @Size(max = 50)
    private String source;

    @NotNull
    private BigDecimal price;

    @Size(max = 100)
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "targetId", referencedColumnName = "id", updatable = false,
            foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    @SQLRestriction("targetType = 'shipping'")
    @OrderBy("id desc")
    private List<DiscountAllocation> discountAllocations;

    @Setter
    @Size(max = 100)
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL)
    @JoinColumn(name = "targetId", referencedColumnName = "id", updatable = false,
            foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    @SQLRestriction("targetType = 'shipping'")
    @OrderBy("id desc")
    private List<TaxLine> taxLines;

    public ShippingLine(
            int id,
            String title,
            String code,
            String source,
            BigDecimal price
    ) {
        this.id = id;
        this.title = title;
        this.code = code;
        this.source = source;
        this.price = price;
    }

    public void addAllocation(DiscountAllocation allocation) {
        if (this.discountAllocations == null) this.discountAllocations = new ArrayList<>();
        this.discountAllocations.add(allocation);
    }

    public BigDecimal getTotalShippingTax() {
        if(CollectionUtils.isEmpty(taxLines)) return BigDecimal.ZERO;
        return this.taxLines.stream()
                .map(TaxLine::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalDiscount() {
        if (CollectionUtils.isEmpty(discountAllocations)) return BigDecimal.ZERO;
        return this.discountAllocations.stream()
                .map(DiscountAllocation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

}
