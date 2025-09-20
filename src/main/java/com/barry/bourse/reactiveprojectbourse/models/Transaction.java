package com.barry.bourse.reactiveprojectbourse.models;


import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document
public class Transaction {

    @Id
    private String id;
    private Instant instant;
    private BigDecimal amount;
    private Company company;

    public Transaction(String id, Instant instant, BigDecimal amount, Company company) {
        this.id = id;
        this.instant = instant;
        this.amount = amount;
        this.company = company;
    }

    public Transaction() {}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Instant getInstant() {
        return instant;
    }

    public void setInstant(Instant instant) {
        this.instant = instant;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Company getCompany() {
        return company;
    }

    public void setCompany(Company company) {
        this.company = company;
    }

    @Override
    public String toString() {
        return "Transaction{" +
                "id='" + id + '\'' +
                ", instant=" + instant +
                ", amount=" + amount +
                ", company=" + company +
                '}';
    }
}
