package com.custom.OrderService.order.domain.transaction.persistence;

import com.custom.OrderService.order.domain.order.model.OrderId;
import com.custom.OrderService.order.domain.transaction.model.OrderTransaction;

import java.util.List;

public interface TransactionRepository {
    void save(OrderTransaction orderTransaction);

    List<OrderTransaction> findByPaymentIds(int storeId, List<Integer> paymentIds);

    List<OrderTransaction> findByOrderId(OrderId id);
}
