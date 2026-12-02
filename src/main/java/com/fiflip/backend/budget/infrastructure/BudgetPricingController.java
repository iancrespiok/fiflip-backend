package com.fiflip.backend.budget.infrastructure;

import com.fiflip.backend.budget.application.BudgetCalculationUseCases;
import com.fiflip.backend.budget.application.BudgetResult;
import com.fiflip.backend.budget.application.RoomInput;
import com.fiflip.backend.budget.domain.FloorType;
import com.fiflip.backend.budget.domain.RoomType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/budget")
public class BudgetPricingController {

    private final BudgetCalculationUseCases budgetCalculationUseCases;

    public BudgetPricingController(BudgetCalculationUseCases budgetCalculationUseCases) {
        this.budgetCalculationUseCases = budgetCalculationUseCases;
    }

    public record RoomRequest(
            @NotNull RoomType type,
            @Positive double largo,
            @Positive double ancho,
            @Positive double altura,
            @NotNull Set<String> itemKeys,
            FloorType floorType) { // opcional: sin él, cerámico

        RoomInput toInput() {
            return new RoomInput(type, largo, ancho, altura, itemKeys, floorType);
        }
    }

    public record CalculateRequest(@NotEmpty @Valid List<RoomRequest> rooms) {
    }

    public record RoomResult(double total) {
    }

    // rooms[i] is the price of request.rooms[i]; total is their sum.
    public record CalculateResponse(double total, List<RoomResult> rooms) {
    }

    @PostMapping("/calculate")
    public CalculateResponse calculate(@Valid @RequestBody CalculateRequest request) {
        List<RoomInput> rooms = request.rooms().stream().map(RoomRequest::toInput).toList();
        BudgetResult result = budgetCalculationUseCases.calculate(rooms);
        return new CalculateResponse(result.total(), result.roomTotals().stream().map(RoomResult::new).toList());
    }
}
