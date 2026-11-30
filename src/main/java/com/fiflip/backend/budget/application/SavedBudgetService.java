package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.SavedBudget;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class SavedBudgetService implements SavedBudgetUseCases {

    private final SavedBudgetRepository repository;

    public SavedBudgetService(SavedBudgetRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<SavedBudget> listBudgets() {
        return repository.findAllOrderedByUpdatedAtDesc();
    }

    @Override
    public Optional<SavedBudget> getBudget(Long id) {
        return repository.findById(id);
    }

    @Override
    public SavedBudget createBudget(SavedBudgetDetails details) {
        return repository.save(SavedBudget.create(details.clientName(), details.priceTotal(), details.usdRate(), details.data()));
    }

    @Override
    public Optional<SavedBudget> updateBudget(Long id, SavedBudgetDetails details) {
        return repository.findById(id)
                .map(existing -> existing.withUpdatedFields(details.clientName(), details.priceTotal(), details.usdRate(), details.data()))
                .map(repository::save);
    }

    @Override
    public boolean deleteBudget(Long id) {
        if (!repository.existsById(id)) {
            return false;
        }
        repository.deleteById(id);
        return true;
    }
}
