package com.fiflip.backend.budget.infrastructure;

import com.fiflip.backend.budget.application.SavedBudgetDetails;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record SavedBudgetRequest(
        @NotBlank @Size(max = 120) String clientName,
        @PositiveOrZero double priceTotal,
        @Positive Double usdRate,
        @NotBlank @Size(max = MAX_DATA_LENGTH) String data) {

    // Un presupuesto con 20 habitaciones y sus ítems ocupa unos pocos KB: esto sobra.
    static final int MAX_DATA_LENGTH = 200_000;

    SavedBudgetDetails toDetails() {
        return new SavedBudgetDetails(clientName.trim(), priceTotal, usdRate, data);
    }
}
