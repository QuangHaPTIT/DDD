package com.custom.OrderService.ddd;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@MappedSuperclass
public abstract class AggregateRoot<R extends AggregateRoot<R>> extends DomainEntity<R> {

    @Transient
    @JsonIgnore
    protected List<DomainEvent> events;

    protected void addEvent(DomainEvent event) {
        if (this.events == null) this.events = new ArrayList<>();
        this.events.add(event);
    }

    public List<DomainEvent> getDomainEvents() {
        return events == null ? Collections.emptyList() : Collections.unmodifiableList(events);
    }

    protected void clearEvents() {
        if (events == null || events.isEmpty()) {
            log.debug("No domain events to clear.");
            return;
        }
        log.debug("Clearing {} domain events.", events.size());
        this.events.clear();
    }
}
