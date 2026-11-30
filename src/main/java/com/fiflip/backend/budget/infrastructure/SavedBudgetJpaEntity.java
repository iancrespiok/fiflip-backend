package com.fiflip.backend.budget.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "saved_budgets")
public class SavedBudgetJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String clientName;

    @Column(nullable = false)
    private double priceTotal;

    private Double usdRate;

    // varchar largo en vez de @Lob: en Postgres un @Lob String termina como oid (large object).
    @Column(nullable = false, length = SavedBudgetRequest.MAX_DATA_LENGTH)
    private String data;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected SavedBudgetJpaEntity() {
    }

    public SavedBudgetJpaEntity(Long id, String clientName, double priceTotal, Double usdRate, String data,
                                Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.clientName = clientName;
        this.priceTotal = priceTotal;
        this.usdRate = usdRate;
        this.data = data;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getClientName() {
        return clientName;
    }

    public double getPriceTotal() {
        return priceTotal;
    }

    public Double getUsdRate() {
        return usdRate;
    }

    public String getData() {
        return data;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
