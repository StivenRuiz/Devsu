package com.bank.account.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Movement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private long accountId;
    @Column(name = "movement_date")
    private LocalDate date;
    private BigDecimal amount;
    private BigDecimal previousBalance;
    private BigDecimal balance;
    private String description;

    protected Movement() {
    }

    public Movement(long accountId, LocalDate date, BigDecimal amount, BigDecimal previousBalance, BigDecimal balance, String description) {
        this.accountId = accountId;
        this.date = date;
        this.amount = amount;
        this.previousBalance = previousBalance;
        this.balance = balance;
        this.description = description;
    }

    public void updateDescription(String description) {
        this.description = description;
    }

    public long getId() {
        return id;
    }

    public long getAccountId() {
        return accountId;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getPreviousBalance() {
        return previousBalance;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getDescription() {
        return description;
    }

    public String getType() {
        return amount.signum() > 0 ? "DEPOSITO" : "RETIRO";
    }
}
