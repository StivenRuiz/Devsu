package com.bank.account.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String accountNumber;
    @Enumerated(EnumType.STRING)
    private Type accountType;
    private BigDecimal initialBalance;
    private BigDecimal availableBalance;
    private boolean active;
    private long customerId;

    protected Account() {
    }

    public Account(String accountNumber, Type accountType, BigDecimal initialBalance, boolean active, long customerId) {
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.initialBalance = initialBalance;
        this.active = active;
        this.customerId = customerId;
        this.availableBalance = initialBalance;
    }

    public void update(String number, Type type, boolean active) {
        this.accountNumber = number;
        this.accountType = type;
        this.active = active;
    }

    public void updateBalance(BigDecimal balance) {
        this.availableBalance = balance;
    }

    public long getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Type getAccountType() {
        return accountType;
    }

    public BigDecimal getInitialBalance() {
        return initialBalance;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }

    public boolean isActive() {
        return active;
    }

    public long getCustomerId() {
        return customerId;
    }

    public enum Type {
        AHORROS, CORRIENTE
    }
}
