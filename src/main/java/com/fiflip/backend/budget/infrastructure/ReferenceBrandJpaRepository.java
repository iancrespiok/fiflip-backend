package com.fiflip.backend.budget.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReferenceBrandJpaRepository extends JpaRepository<ReferenceBrandJpaEntity, String> {
    List<ReferenceBrandJpaEntity> findAllByOrderByPositionAsc();
}
