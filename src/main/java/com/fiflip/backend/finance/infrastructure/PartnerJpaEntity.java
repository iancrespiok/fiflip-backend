package com.fiflip.backend.finance.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "finance_partners")
public class PartnerJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 20)
    private String kind;

    private String email;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false)
    private boolean active;

    protected PartnerJpaEntity() {
    }

    public PartnerJpaEntity(Long id, String name, String kind, String email, String notes, boolean active) {
        this.id = id;
        this.name = name;
        this.kind = kind;
        this.email = email;
        this.notes = notes;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getKind() {
        return kind;
    }

    public String getEmail() {
        return email;
    }

    public String getNotes() {
        return notes;
    }

    public boolean isActive() {
        return active;
    }
}
