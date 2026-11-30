package com.fiflip.backend.budget;

import com.fiflip.backend.budget.application.SavedBudgetDetails;
import com.fiflip.backend.budget.application.SavedBudgetUseCases;
import com.fiflip.backend.budget.domain.SavedBudget;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:budgets;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class SavedBudgetPersistenceTests {

    @Autowired
    private SavedBudgetUseCases budgets;

    @Test
    void savesUpdatesAndDeletesABudgetKeepingItsJsonIntact() {
        String data = "{\"rooms\":[" + "{\"nombre\":\"Baño\"},".repeat(2000) + "{}]}"; // ~36 KB
        SavedBudget created = budgets.createBudget(new SavedBudgetDetails("Meli", 1000, 1200.0, data));

        SavedBudget updated = budgets.updateBudget(created.id(), new SavedBudgetDetails("Meli Pérez", 2000, null, data)).orElseThrow();

        SavedBudget loaded = budgets.getBudget(created.id()).orElseThrow();
        assertEquals("Meli Pérez", loaded.clientName());
        assertEquals(2000, loaded.priceTotal());
        assertEquals(data, loaded.data());
        assertEquals(created.createdAt().toEpochMilli(), updated.createdAt().toEpochMilli());
        assertTrue(budgets.listBudgets().stream().anyMatch(b -> b.id().equals(created.id())));

        assertTrue(budgets.deleteBudget(created.id()));
        assertFalse(budgets.getBudget(created.id()).isPresent());
    }
}
