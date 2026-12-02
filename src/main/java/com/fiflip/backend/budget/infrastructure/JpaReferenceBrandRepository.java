package com.fiflip.backend.budget.infrastructure;

import com.fiflip.backend.budget.application.ReferenceBrandRepository;
import com.fiflip.backend.budget.domain.ReferenceBrand;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class JpaReferenceBrandRepository implements ReferenceBrandRepository {

    private final ReferenceBrandJpaRepository jpaRepository;

    public JpaReferenceBrandRepository(ReferenceBrandJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<ReferenceBrand> findAllOrdered() {
        return jpaRepository.findAllByOrderByPositionAsc().stream().map(ReferenceBrandJpaEntity::toDomain).toList();
    }

    @Override
    public Optional<ReferenceBrand> findByKey(String key) {
        return jpaRepository.findById(key).map(ReferenceBrandJpaEntity::toDomain);
    }

    @Override
    public ReferenceBrand save(ReferenceBrand brand) {
        return jpaRepository.save(new ReferenceBrandJpaEntity(brand)).toDomain();
    }

    @Override
    public boolean existsByKey(String key) {
        return jpaRepository.existsById(key);
    }
}
