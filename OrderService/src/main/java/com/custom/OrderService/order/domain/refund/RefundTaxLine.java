package com.custom.OrderService.order.domain.refund;

import com.custom.OrderService.order.domain.order.model.Order;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@NoArgsConstructor
@Entity
@Table(name = "refund_tax_lines")
public class RefundTaxLine {
    @JsonIgnore
    @Setter
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "orderId", referencedColumnName = "orderId")
    })
    private Order aggRoot;

    @Id
    private int id;

    @Min(1)
    private int taxLineId;

    @NotNull
    @Positive
    private BigDecimal amount;

    @NotNull
    private Instant createdAt;

    public RefundTaxLine(
            int id,
            Integer taxLineId,
            BigDecimal amount
    ) {
        this.id = id;
        this.taxLineId = taxLineId;
        this.amount = amount;
        this.createdAt = Instant.now();
    }

    public void updateAmount(BigDecimal totalAmount) {
        this.amount = totalAmount;
    }
}
