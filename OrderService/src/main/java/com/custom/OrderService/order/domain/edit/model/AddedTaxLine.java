package com.custom.OrderService.order.domain.edit.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Currency;
import java.util.UUID;

@Getter
@Entity
@NoArgsConstructor
@Table(name = "order_edit_tax_line")
public class AddedTaxLine {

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

    @NotNull
    private String targetId; // ID của AddedLineItem bị đánh thuế

    @NotBlank
    @Size(max = 255)
    private String title;

    private BigDecimal rate; // tí lệ thuế (0.1 = 10%)

    @NotNull
    private BigDecimal price; // Số tiền thuế thực tế phải trả

    private BigDecimal quantity; // số lượng sản phẩm

    @NotNull
    private Instant updatedAt;

    @Version
    private Instant version;

    public AddedTaxLine(
            UUID id,
            String title,
            String targetId, // của LineItem nào
            BigDecimal quantity,
            BigDecimal rate,
            boolean taxIncluded, // Thuế đã bao gồm trong giá chưa
            BigDecimal totalPrice, // Tổng tiền của line item
            Currency currency
    ) {
        this.id = id;
        this.title = title;
        this.targetId = targetId;
        this.quantity = quantity;
        this.rate = rate;

        this.updatedAt = Instant.now();
    }

    private BigDecimal calculatePrice(BigDecimal rate, BigDecimal totalPrice, boolean taxIncluded, Currency currency) {
        var amount = rate.multiply(totalPrice); // Tạm tính: rate * totalPrice

        if (taxIncluded) {
            // Nếu totalPrice đã bao gồm thuế => tách phần thuế ra
            amount = amount.divide(
                    this.rate.add(BigDecimal.ONE),
                    currency.getDefaultFractionDigits(),
                    RoundingMode.CEILING
            );
        } else {
            // Nếu totalPrice chưa bao gồm thuế => thuế = rate * totalPrice
            amount = amount.setScale(currency.getDefaultFractionDigits(), RoundingMode.CEILING);
        }
        return amount;
    }

    public BigDecimal updatePrice(BigDecimal lineItemSubtotal, BigDecimal quantity, boolean taxIncluded, Currency currency) {
        var oldPrice = this.price;
        this.price = this.calculatePrice(this.rate, lineItemSubtotal, taxIncluded, currency);
        this.quantity = quantity;
        this.updatedAt = Instant.now();

        return price.subtract(oldPrice);
    }
}
