package com.custom.OrderService.order.domain.fulfillment;

import com.custom.OrderService.ddd.NestedDomainEntity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.validation.constraints.Min;
import java.time.Instant;

@Getter
@Entity
@Table(name = "fulfillment_line_items")
@NoArgsConstructor
public class FulfillmentLineItem extends NestedDomainEntity<Fulfillment> {
    @JsonIgnore
    @ManyToOne
    @JoinColumns({
            @JoinColumn(name = "storeId", referencedColumnName = "storeId"),
            @JoinColumn(name = "fulfillmentId", referencedColumnName = "id")
    })
    private Fulfillment fulfillment;

    @Id
    private int id;

    private Integer orderId;

    private Integer lineItemId;

    @Min(1)
    private int quantity; // số lượng dự định giao

    private Integer effectiveQuantity; // số lượng thực tế đã giao

    @Version
    private Integer version;

    @CreationTimestamp
    private Instant createdOn;

    public FulfillmentLineItem(
            int id,
            int orderId,
            int lineItemId,
            Integer quantity,
            Integer effectiveQuantity
    ) {
        this.id = id;
        this.orderId = orderId;
        this.lineItemId = lineItemId;
        this.quantity = quantity;
        this.effectiveQuantity = effectiveQuantity;
    }

    @Override
    protected Fulfillment getAggRoot() {
        return this.fulfillment;
    }
}
