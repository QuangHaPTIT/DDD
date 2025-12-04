package com.example.Product_Service.ddd;

import java.time.Instant;

public interface DomainEvent {
    Instant happenedAt();

    String getEventName();
}