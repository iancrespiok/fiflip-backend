package com.fiflip.backend.budget.infrastructure;

import com.fiflip.backend.budget.application.SavedBudgetRepository;
import com.fiflip.backend.budget.domain.SavedBudget;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class JpaSavedBudgetRepository implements SavedBudgetRepository {

    private final SavedBudgetJpaRepository jpaRepository;

    public JpaSavedBudgetRepository(SavedBudgetJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<SavedBudget> findAllOrderedByUpdatedAtDesc() {
        return jpaRepository.findAllByOrderByUpdatedAtDesc().stream().map(JpaSavedBudgetRepository::toDomain).toList();
    }

    @Override
    public Optional<SavedBudget> findById(Long id) {
        return jpaRepository.findById(id).map(JpaSavedBudgetRepository::toDomain);
    }

    @Override
    public SavedBudget save(SavedBudget budget) {
        SavedBudgetJpaEntity entity = new SavedBudgetJpaEntity(budget.id(), budget.clientName(), budget.priceTotal(),
                budget.usdRate(), budget.data(), budget.createdAt(), budget.updatedAt());
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public boolean existsById(Long id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    private static SavedBudget toDomain(SavedBudgetJpaEntity entity) {
        return new SavedBudget(entity.getId(), entity.getClientName(), entity.getPriceTotal(), entity.getUsdRate(),
                entity.getData(), entity.getCreatedAt(), entity.getUpdatedAt());
    }
}
