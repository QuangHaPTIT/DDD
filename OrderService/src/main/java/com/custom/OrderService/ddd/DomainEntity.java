package com.custom.OrderService.ddd;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@MappedSuperclass
public abstract class DomainEntity<R extends AggregateRoot<R>> {
    @Transient
    private boolean isNew = true;

    @JsonIgnore
    public boolean isNew() {
        return this.isNew;
    }

    @PrePersist
    @PostLoad
    public void markNotNew() {
        this.isNew = false;
    }

    protected void checkRule(String errorKey, DomainRule rule) {
        if (rule.isBroken()) {
            throw new IllegalArgumentException(rule.message());
        }
    }

    protected void checkRule(DomainRule rule) {
        if (rule.isBroken()) {
            throw new IllegalArgumentException(rule.message());
        }
    }
}
