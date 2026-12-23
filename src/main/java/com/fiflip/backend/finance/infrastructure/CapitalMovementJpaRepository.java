package com.fiflip.backend.finance.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CapitalMovementJpaRepository extends JpaRepository<CapitalMovementJpaEntity, Long> {
    List<CapitalMovementJpaEntity> findAllByOrderByDateDescIdDesc();

    boolean existsByPartnerId(Long partnerId);
}
