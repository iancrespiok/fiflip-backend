package com.fiflip.backend.budget.infrastructure;

import com.fiflip.backend.budget.domain.ReferenceBrand;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "reference_brands")
public class ReferenceBrandJpaEntity {

    @Id
    @Column(name = "brand_key")
    private String key;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private int position;

    @Column(nullable = false, length = ReferenceBrand.MAX_BRANDS_LENGTH)
    private String brands;

    protected ReferenceBrandJpaEntity() {
    }

    ReferenceBrandJpaEntity(ReferenceBrand brand) {
        this.key = brand.key();
        this.label = brand.label();
        this.position = brand.position();
        this.brands = brand.brands();
    }

    ReferenceBrand toDomain() {
        return new ReferenceBrand(key, label, position, brands);
    }
}
