package com.fiflip.backend.finance.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "finance_capital_movements")
public class CapitalMovementJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long partnerId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false)
    private double amount;

    private Double rate;

    @Column(length = 500)
    private String note;

    protected CapitalMovementJpaEntity() {
    }

    public CapitalMovementJpaEntity(Long id, Long partnerId, LocalDate date, String type, String currency, double amount,
                                    Double rate, String note) {
        this.id = id;
        this.partnerId = partnerId;
        this.date = date;
        this.type = type;
        this.currency = currency;
        this.amount = amount;
        this.rate = rate;
        this.note = note;
    }

    public Long getId() {
        return id;
    }

    public Long getPartnerId() {
        return partnerId;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getType() {
        return type;
    }

    public String getCurrency() {
        return currency;
    }

    public double getAmount() {
        return amount;
    }

    public Double getRate() {
        return rate;
    }

    public String getNote() {
        return note;
    }
}
