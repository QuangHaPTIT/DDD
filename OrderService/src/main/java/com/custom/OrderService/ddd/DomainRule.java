package com.custom.OrderService.ddd;

public interface DomainRule {
    boolean isBroken();

    String message();
}
