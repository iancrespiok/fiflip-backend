package com.fiflip.backend.finance.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "finance_operations")
public class FinanceOperationJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String type;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 40)
    private String status;

    // Ids de socios e inversores separados por coma ("3,5"): son pocos y solo se filtran en memoria.
    @Column(nullable = false, length = 1000)
    private String memberIds;

    // varchar largo en vez de @Lob: en Postgres un @Lob String termina como oid (large object).
    @Column(nullable = false, length = OperationRequest.MAX_DATA_LENGTH)
    private String data;

    @Column(nullable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected FinanceOperationJpaEntity() {
    }

    public FinanceOperationJpaEntity(Long id, String type, String name, String status, String memberIds, String data,
                                     Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.status = status;
        this.memberIds = memberIds;
        this.data = data;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getStatus() {
        return status;
    }

    public String getMemberIds() {
        return memberIds;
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
