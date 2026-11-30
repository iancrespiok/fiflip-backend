package com.fiflip.backend.budget.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavedBudgetJpaRepository extends JpaRepository<SavedBudgetJpaEntity, Long> {
    List<SavedBudgetJpaEntity> findAllByOrderByUpdatedAtDesc();
}
