package com.custom.OrderService.order.domain.order.model;

import com.custom.OrderService.ddd.NestedDomainEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.persistence.*;
import lombok.*;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.SQLRestriction;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class LineItem extends NestedDomainEntity<Order> {

    @JsonIgnore
    @ManyToOne
    @Setter
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "orderId", referencedColumnName = "id")
    })
    private Order aggRoot;

    @Id
    private int id;

    @Min(1)
    private int quantity;

    @NotNull
    @Min(0)
    private BigDecimal price;

    private int fulfillableQuantity;

    @Enumerated(EnumType.STRING)
    private FulfillmentStatus fulfillmentStatus;

    @JsonUnwrapped
    @Valid
    @Enumerated
    private VariantInfo variantInfo;

    @Size(max = 100)
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    @JoinColumn(name = "targetId", referencedColumnName = "id", updatable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    @SQLRestriction("targetType = 'line_item'")
    @OrderBy("id desc")
    private List<DiscountAllocation> discountAllocations;

    @Size(max = 100)
    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    @JoinColumn(name = "targetId", referencedColumnName = "id", updatable = false, foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT))
    @SQLRestriction("targetType = 'line_item'")
    @OrderBy("id desc")
    private List<TaxLine> taxLines;

    private boolean taxable;

    private BigDecimal discountedUnitPrice;

    private BigDecimal discountedTotal;

    private BigDecimal originalTotal;

    private int currentQuantity;

    private int nonFulfillableQuantity;

    private int refundableQuantity;

    private String combinationLineKey;

    @Transient
    private Integer editingLocationId;

    @Version
    private Integer version;

    public LineItem(
            int id,
            int quantity,
            BigDecimal price,
            VariantInfo variantInfo,
            List<OrderCustomAttribute> properties,
            List<TaxLine> taxLines,
            Boolean taxable,
            String discountCode,
            BigDecimal discount,
            String componentLineKey
    ) {
        this.id = id;
        this.quantity = quantity;
        this.price = price;
        this.fulfillableQuantity = quantity;
        this.internalSetVariantInfo(variantInfo);
        this.combinationLineKey = componentLineKey;

        this.taxable = taxable;
        this.changeTax(taxLines);

        this.currentQuantity = this.quantity;
        this.refundableQuantity = this.quantity;

        this.originalTotal = this.price.multiply(BigDecimal.valueOf(this.quantity));
        this.discountedTotal = this.originalTotal;
        this.discountedUnitPrice = this.price;
    }

    public BigDecimal getOrderDiscount() {
        return filterDiscount(rule -> rule.getRuleType() == DiscountApplication.RuleType.order);
    }

    // Tính tổng tất cả các khoản giảm giá(discount) mà LineItem này nhận được, không phân biệt loại giảm giá
    public BigDecimal getProductDiscount() {
        return filterDiscount(rule -> rule.getRuleType() == DiscountApplication.RuleType.product);
    }

    private BigDecimal filterDiscount(Predicate<DiscountApplication> condition) {
        assert this.aggRoot != null;

        if (CollectionUtils.isEmpty(this.discountAllocations)) return BigDecimal.ZERO;
        var applications = this.aggRoot.getDiscountApplications();
        return this.discountAllocations.stream()
                .filter(discount -> {
                    var application = applications.get(discount.getApplicationIndex());
                    return condition.test(application);
                })
                .map(DiscountAllocation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void internalSetVariantInfo(VariantInfo variantInfo) {
        Objects.requireNonNull(variantInfo);
        //NOTE: auto fill name for variantInfo
        StringBuilder nameBuilder = new StringBuilder(variantInfo.getTitle());
        String variantTitle = variantInfo.getVariantTitle();

        if (StringUtils.isNotBlank(variantTitle) && !"Default Title".equals(variantTitle)) {
            nameBuilder.append(" - ").append(variantTitle);
        }

        variantInfo.setName(nameBuilder.toString());
        this.variantInfo = variantInfo;
    }

    public void addAllocation(DiscountAllocation allocation) {
        if (this.discountAllocations == null) this.discountAllocations = new ArrayList<>();
        this.discountAllocations.add(allocation);

    }

    public BigDecimal getTotalTax() {
        if(CollectionUtils.isEmpty(this.taxLines)) return BigDecimal.ZERO;
        return this.taxLines.stream()
                .map(TaxLine::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void calculateDiscount() {
        assert this.aggRoot != null;

        if (this.price.signum() <= 0) return;
        var quantityDecimal = BigDecimal.valueOf(this.quantity);
        var totalPrice = this.price.multiply(quantityDecimal);

        var totalDiscount = getTotalDiscount().min(totalPrice);

        this.discountedTotal = totalPrice.subtract(totalDiscount);
        var currency = this.aggRoot.getMoneyInfo().getCurrency();
        this.discountedUnitPrice = this.discountedTotal
                .divide(quantityDecimal, currency.getDefaultFractionDigits(), RoundingMode.FLOOR);
    }

    public BigDecimal getTotalDiscount() {
        if (CollectionUtils.isEmpty(this.discountAllocations)) return BigDecimal.ZERO;
        return this.discountAllocations.stream()
                .map(DiscountAllocation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void changeTax(List<TaxLine> taxLines) {
        if (CollectionUtils.isEmpty(taxLines)) return;
        this.taxLines = taxLines;
    }

    public enum FulfillmentStatus {
        partial,
        fulfilled,
        restocked
    }
}
