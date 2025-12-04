package com.custom.OrderService.order.domain.edit.persistence;

import com.custom.OrderService.order.domain.edit.model.OrderEdit;
import com.custom.OrderService.order.domain.edit.model.OrderEditId;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JpaOrderEditRepository implements OrderEditRepository{

    private final EntityManager entityManager;

    @Override
    public void save(OrderEdit orderEdit) {

    }

    @Override
    public OrderEdit findById(OrderEditId orderEditId) {
        return null;
    }
}
