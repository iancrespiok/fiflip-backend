package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.SavedBudget;

import java.util.List;
import java.util.Optional;

public interface SavedBudgetUseCases {

    List<SavedBudget> listBudgets();

    Optional<SavedBudget> getBudget(Long id);

    SavedBudget createBudget(SavedBudgetDetails details);

    Optional<SavedBudget> updateBudget(Long id, SavedBudgetDetails details);

    boolean deleteBudget(Long id);
}
