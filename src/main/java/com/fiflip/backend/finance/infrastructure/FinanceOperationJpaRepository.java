package com.fiflip.backend.finance.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FinanceOperationJpaRepository extends JpaRepository<FinanceOperationJpaEntity, Long> {
    List<FinanceOperationJpaEntity> findAllByOrderByUpdatedAtDesc();
}
