package com.example.Product_Service.ddd;

public interface DomainRule {
    boolean isBroken();

    String message();
}
