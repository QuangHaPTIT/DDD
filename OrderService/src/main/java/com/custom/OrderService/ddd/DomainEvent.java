package com.custom.OrderService.ddd;

import java.time.Instant;

public interface DomainEvent {
    Instant happenedAt();

    String eventName();
}
