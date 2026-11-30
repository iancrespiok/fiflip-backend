package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.SavedBudget;

import java.util.List;
import java.util.Optional;

public interface SavedBudgetRepository {

    List<SavedBudget> findAllOrderedByUpdatedAtDesc();

    Optional<SavedBudget> findById(Long id);

    SavedBudget save(SavedBudget budget);

    boolean existsById(Long id);

    void deleteById(Long id);
}
