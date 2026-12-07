package com.bank.account.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class CustomerProjection {
    @Id
    private Long customerId;
    private String name;
    private boolean active;
    private boolean deleted;
    private long eventId;

    protected CustomerProjection() {
    }

    public String name() {
        return name;
    }
}
