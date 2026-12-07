package com.bank.customer.domain;

import jakarta.persistence.Entity;

@Entity
public class Customer extends Person {
    private String passwordHash;
    private boolean active;

    protected Customer() {
    }

    public Customer(String name, String gender, int age, String identification,
                    String address, String phone, String passwordHash, boolean active) {
        update(name, gender, age, identification, address, phone, passwordHash, active);
    }

    public void update(String name, String gender, int age, String identification,
                       String address, String phone, String passwordHash, boolean active) {
        updatePersonalDetails(name, gender, age, identification, address, phone);
        this.passwordHash = passwordHash;
        this.active = active;
    }

    public boolean isActive() {
        return active;
    }
}
