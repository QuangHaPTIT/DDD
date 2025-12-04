package com.custom.OrderService.order.domain.payment.persistence;

import com.custom.OrderService.order.domain.payment.model.Payment;

import java.util.List;

public interface PaymentRepository {
    List<Payment> findAvailableByCheckoutToken(int storeId, String checkoutToken);
}
