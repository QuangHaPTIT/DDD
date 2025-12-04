package com.custom.OrderService.order.domain.transaction.model;

import com.custom.OrderService.ddd.AggregateRoot;
import com.custom.OrderService.order.application.converter.AbstractEnumConverter;
import com.custom.OrderService.order.application.converter.CustomEnumValue;
import com.custom.OrderService.order.domain.order.model.Order;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;

@Getter
@Entity
@Table(name = "order_transactions")
public class OrderTransaction extends AggregateRoot<OrderTransaction> {
    @EmbeddedId
    private OrderTransactionId id;

    private Integer orderId;

    private Integer refundId;

    private Integer parentId;

    @Size(max = 50)
    private String sourceName;

    @Valid
    @Embedded
    @JsonUnwrapped
    private ClientInfo clientInfo;

    @Size(max = 250)
    private String gateway;

    @NotNull
    private BigDecimal amount;

    @NotBlank
    @Size(max = 3)
    private String currency;

    @NotNull
    @Convert(converter = Kind.Converter.class)
    private Kind kind;

    @Enumerated(value = EnumType.STRING)
    private Status status;

    @Size(max = 50)
    private String authorization;

    @Size(max = 50)
    private String errorCode;

    @Size(max = 50)
    private String message;

    @Valid
    @Embedded
    @JsonUnwrapped
    private PaymentInfo paymentInfo;

    @Version
    private Integer version;

    public void resolveOrder(Order order) {
        this.orderId = order.getId().getId();
        if (StringUtils.isBlank(this.sourceName)) {
            this.sourceName = order.getTracingInfo().getSourceName();
        }
    }

    public boolean isCaptureOrSale() {
        return this.kind == Kind.capture || this.kind == Kind.sale;
    }

    @RequiredArgsConstructor
    public enum Kind implements CustomEnumValue<String> {
        sale("sale"),
        authorization("authorization"),
        capture("capture"),
        refund("refund"),
        _void("void");

        private final String value;

        @Override
        public String getValue() {
            return this.value;
        }

        static class Converter extends AbstractEnumConverter<Kind, String> {
            public Converter() {
                super(Kind.class);
            }
        }
    }

    public enum Status {
        pending,
        success,
        failure,
        error
    }
}
