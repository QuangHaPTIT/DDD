package com.custom.OrderService.order.domain.transaction.persistence;

import com.custom.OrderService.order.domain.order.model.OrderId;
import com.custom.OrderService.order.domain.payment.model.Payment;
import com.custom.OrderService.order.domain.transaction.model.OrderTransaction;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class JpaTransactionRepository implements TransactionRepository {
    private final EntityManager entityManager;

    @Override
    public void save(OrderTransaction orderTransaction) {
        var isNew = orderTransaction.isNew();
        if (isNew) {
            entityManager.persist(orderTransaction);
        } else {
            entityManager.merge(orderTransaction);
        }
        entityManager.flush();
    }

    @Override
    public List<OrderTransaction> findByPaymentIds(int storeId, List<Integer> paymentIds) {
        return entityManager.createQuery(
                        "SELECT ot FROM OrderTransaction ot" +
                                "JOIN Order o ON ot.orderId = o.id.id" +
                                "JOIN Payment p ON p.orderId = o.id.id" +
                                "WHERE ot.id.storeId = :storeId" +
                                "AND p.id.paymentId IN (:paymentIds)", OrderTransaction.class)
                .setParameter("storeId", storeId)
                .setParameter("ids", paymentIds)
                .getResultList();
    }

    @Override
    public List<OrderTransaction> findByOrderId(OrderId id) {
        return entityManager.createQuery(
                        "SELECT ot FROM OrderTransaction ot " +
                                "WHERE orderId = :orderId AND storeId = :storeId", OrderTransaction.class)
                .setParameter("storeId", id.getStoreId())
                .setParameter("orderId", id.getId())
                .getResultList();
    }
}
