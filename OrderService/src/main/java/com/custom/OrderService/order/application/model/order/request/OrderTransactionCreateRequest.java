package com.custom.OrderService.order.application.model.order.request;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
public class OrderTransactionCreateRequest {
    private Integer orderId;
    private Integer locationId;

    private @Size(max = 250) String gateway;
    private @Size(max = 20) String processingMethod;

    private @Size(max = 50) String authorization;
    private @Size(max = 50) String errorCode;
    private @Size(max = 500) String message;

    private @Size(max = 50) String sourceName;
    private @Size(max = 50) String deviceId;
    private @Min(0) Integer parentId;

    private BigDecimal amount;

    private @Size(max = 3) String currency;

    private boolean sendNotification;

    private Instant processedAt;

    //

}
