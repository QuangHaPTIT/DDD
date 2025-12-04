package com.custom.OrderService.order.domain.payment.persistence;

import com.custom.OrderService.order.domain.payment.model.Payment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class JpaPaymentRepository implements PaymentRepository{

    private final EntityManager entityManager;

    @Override
    public List<Payment> findAvailableByCheckoutToken(int storeId, String checkoutToken) {
        String jpql = """
                SELECT p FROM Payment p WHERE p.locationId = :storeId
                AND p.clientInfo.checkoutToken = :checkoutToken
                AND p.status IN('pending', 'processing')
                ORDER BY p.createdOn DESC
                """;

        TypedQuery<Payment> query = entityManager.createQuery(jpql, Payment.class);
        query.setParameter("storeId", storeId);
        query.setParameter("checkoutToken", checkoutToken);

        return query.getResultList();
    }
}
