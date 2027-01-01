package com.fiflip.backend.finance.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PartnerJpaRepository extends JpaRepository<PartnerJpaEntity, Long> {
    List<PartnerJpaEntity> findAllByOrderByNameAsc();

    Optional<PartnerJpaEntity> findFirstByEmail(String email);
}
