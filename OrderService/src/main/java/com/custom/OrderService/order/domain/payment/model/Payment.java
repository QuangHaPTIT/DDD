package com.custom.OrderService.order.domain.payment.model;

import com.custom.OrderService.order.application.converter.MapObjectConverter;
import com.custom.OrderService.order.domain.order.model.PaymentMethodInfo;
import com.custom.OrderService.order.domain.transaction.model.ClientInfo;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Getter
@Entity
public class Payment implements Serializable {

    @EmbeddedId
    private PaymentId id;

    private String uniqueToken;

    @JsonUnwrapped
    @Embedded
    @Valid
    private PaymentIdentifyMutation identifyMutation;

    @JsonUnwrapped
    @Embedded
    private PaymentMethodInfo paymentMethod;

    @Size(max = 50)
    private String sourceName;

    private Integer locationId;

    @JsonUnwrapped
    @Embedded
    @Valid
    private ClientInfo clientInfo = new ClientInfo();

    @Enumerated(value = EnumType.STRING)
    private PaymentStatus status;

    @Size(max = 500)
    private String message;

    @AttributeOverrides({
            @AttributeOverride(name = "redirectUrl", column = @Column(name = "nextActionRedirectUrl")),
            @AttributeOverride(name = "qrCode", column = @Column(name = "nextActionQrCode")),
            @AttributeOverride(name = "terminalId", column = @Column(name = "nextActionTerminalId"))
    })
    @Embedded
    private @Valid PaymentNextAction nextAction;

    @AttributeOverrides({
          @AttributeOverride(name = "accountNumber", column = @Column(name = "receiverAccountNumber")),
          @AttributeOverride(name = "accountName", column = @Column(name = "receiverAccountName")),
          @AttributeOverride(name = "description", column = @Column(name = "receiverDescription"))
    })
    @Embedded
    private @Valid ReceiverInfo receiverInfo;

    @AttributeOverrides({
            @AttributeOverride(name = "message", column = @Column(name = "checkoutCompletionMessage")),
            @AttributeOverride(name = "status", column = @Column(name = "checkoutCompletionStatus"))
    })
    @Embedded
    private @Valid CheckoutCompletion checkoutCompletion;

    private String currency;

    private BigDecimal amount;

    private String reference;

    @Size(max = 255)
    private String billNumber;

    @Size(max = 255)
    private String note;

    @Size(max = 50)
    @Convert(converter = MapObjectConverter.class)
    private Map<@NotBlank @Size(max = 50) String, Object> receipt;

    @Version
    private int version;

    private Instant completedOn;

    private Instant cancelledOn;

    @CreationTimestamp
    private Instant createdOn;

    @UpdateTimestamp
    private Instant modifiedOn;

    public enum PaymentStatus {
        pending, processing, success, failure
    }
}
