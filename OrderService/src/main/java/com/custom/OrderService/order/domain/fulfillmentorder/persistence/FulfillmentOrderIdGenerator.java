package com.custom.OrderService.order.domain.fulfillmentorder.persistence;

public interface FulfillmentOrderIdGenerator {
    int generateFulfillmentOrderId();
    int generateFulfillmentOrderLineId();
}
