package com.custom.OrderService.order.domain.edit.model;

import com.custom.OrderService.ddd.AggregateRoot;
import com.custom.OrderService.order.application.model.draftorder.TaxSettingValue;
import com.custom.OrderService.order.application.service.orderedit.TaxContext;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.UUID;

@Slf4j
@Getter
@Entity
@NoArgsConstructor
@Table(name = "order_edits")
public class OrderEdit extends AggregateRoot<OrderEdit> {
    @EmbeddedId
    private OrderEditId id;

    @Min(1)
    private int orderId;

    @Min(0)
    private int orderVersion;

    private boolean committed;

    private Instant committedAt;

    private Currency currency;

    private BigDecimal subtotalLineItemQuantity; // Tổng số lượng items sau edit

    private BigDecimal subtotalPrice; // Tổng tiền hàng sau edit(đã tính theo giá sau triết khấu từng item, nhưng chưa tính thuế, phí ship, giảm giá toàn giỏ, cart discount

    private BigDecimal cartDiscountAmount; // Tổng discount áp dụng

    private BigDecimal totalPrice; // Tổng cuối cùng sau edit(sau khi đã có subtotal price thì sẽ tính toán thêm và trừ đi giảm giá, phí ship, giảm giá giỏ hàng, voucher)

    private BigDecimal totalOutstanding; // Số tiền còn lại phải trả

    @OneToMany(mappedBy = "orderEdit", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid AddedLineItem> lineItems = new ArrayList<>();

    @OneToMany(mappedBy = "orderEdit", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<AddedTaxLine> taxLines = new ArrayList<>();

    @OneToMany(mappedBy = "orderEdit", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid AddedDiscountApplication> discountApplications;

    @OneToMany(mappedBy = "orderEdit", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<@Valid AddedDiscountAllocation> discountAllocations;

    @OneToMany(mappedBy = "orderEdit", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<OrderStagedChange> changes = new ArrayList<>();

    @NotNull
    private Instant createdAt;

    @NotNull
    private Instant updatedAt;

    @Version
    private Integer version;

    public OrderEdit(
            OrderEditId id,
            int orderId,
            Currency currency,
            BigDecimal subtotalLineItemQuantity,
            BigDecimal subtotalPrice,
            BigDecimal cartDiscountAmount,
            BigDecimal totalPrice,
            BigDecimal totalOutstanding
    ) {
        this.id = id;
        this.orderId = orderId;

        this.currency = currency;

        this.subtotalLineItemQuantity =subtotalLineItemQuantity;
        this.subtotalPrice = subtotalPrice;
        this.cartDiscountAmount = cartDiscountAmount;
        this.totalPrice = totalPrice;
        this.totalOutstanding = totalOutstanding;

        this.orderVersion = 1;

        this.createdAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public void addLineItem(AddedLineItem lineItem, TaxContext taxContext) {
        lineItem.setOrderEdit(this);
        this.lineItems.add(lineItem);

        this.subtotalLineItemQuantity = this.subtotalLineItemQuantity.add(lineItem.getEditableQuantity());

        this.adjustPrice(lineItem.getEditableSubtotal());

        if (taxContext.isCalculateTax()) {
            var taxRate = taxContext.getApplyTaxRateFor(lineItem.getProductId());

        }

    }

    private void adjustPrice(BigDecimal adjustmentAmount) {
        this.subtotalPrice = this.subtotalPrice.add(adjustmentAmount);
        this.totalPrice = this.totalPrice.add(adjustmentAmount);
        this.totalOutstanding = this.totalOutstanding.add(adjustmentAmount);
    }

    private void createNewTaxLine(AddedLineItem lineItem, TaxSettingValue taxRate, boolean taxIncluded) {
        var taxLine = new AddedTaxLine(
                UUID.randomUUID(),
                taxRate.getTitle(),
                lineItem.getId().toString(),
                lineItem.getEditableQuantity(),
                taxRate.getRate(),
                taxIncluded,
                lineItem.getEditableSubtotal(),
                this.currency
        );

        taxLine.setOrderEdit(this);
        this.taxLines.add(taxLine);

    }

    private void adjustTaxPrice(BigDecimal price, boolean taxIncluded) {
        if (!taxIncluded) {
            this.totalPrice = this.totalPrice.add(price);
            this.totalOutstanding = this.totalOutstanding.add(price);
        }
    }
}
