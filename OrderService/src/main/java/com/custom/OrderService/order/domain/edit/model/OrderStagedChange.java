package com.custom.OrderService.order.domain.edit.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Getter
@Slf4j
@Entity
@Table(name = "order_edit_staged_changes")
public class OrderStagedChange {
}
