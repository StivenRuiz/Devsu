package com.bank.customer.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "customer_outbox")
public class CustomerOutboxEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private long customerId;
    private String name;
    private boolean active;
    private boolean deleted;

    protected CustomerOutboxEntry() {
    }

    public CustomerOutboxEntry(long customerId, String name, boolean active, boolean deleted) {
        this.customerId = customerId;
        this.name = name;
        this.active = active;
        this.deleted = deleted;
    }

    public long id() {
        return id;
    }

    public long customerId() {
        return customerId;
    }

    public String name() {
        return name;
    }

    public boolean active() {
        return active;
    }

    public boolean deleted() {
        return deleted;
    }
}
