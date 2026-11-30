package com.fiflip.backend.budget.infrastructure;

import com.fiflip.backend.budget.application.SavedBudgetUseCases;
import com.fiflip.backend.budget.domain.SavedBudget;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/admin/budgets")
public class AdminSavedBudgetController {

    private final SavedBudgetUseCases savedBudgetUseCases;

    public AdminSavedBudgetController(SavedBudgetUseCases savedBudgetUseCases) {
        this.savedBudgetUseCases = savedBudgetUseCases;
    }

    // El listado no trae el JSON completo de cada presupuesto: se pide al abrir uno.
    public record SavedBudgetSummary(Long id, String clientName, double priceTotal, Double usdRate,
                                     Instant createdAt, Instant updatedAt) {
        static SavedBudgetSummary of(SavedBudget budget) {
            return new SavedBudgetSummary(budget.id(), budget.clientName(), budget.priceTotal(), budget.usdRate(),
                    budget.createdAt(), budget.updatedAt());
        }
    }

    @GetMapping
    public List<SavedBudgetSummary> list() {
        return savedBudgetUseCases.listBudgets().stream().map(SavedBudgetSummary::of).toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<SavedBudget> get(@PathVariable Long id) {
        return savedBudgetUseCases.getBudget(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public SavedBudget create(@Valid @RequestBody SavedBudgetRequest request) {
        return savedBudgetUseCases.createBudget(request.toDetails());
    }

    @PutMapping("/{id}")
    public ResponseEntity<SavedBudget> update(@PathVariable Long id, @Valid @RequestBody SavedBudgetRequest request) {
        return savedBudgetUseCases.updateBudget(id, request.toDetails())
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!savedBudgetUseCases.deleteBudget(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.noContent().build();
    }
}
