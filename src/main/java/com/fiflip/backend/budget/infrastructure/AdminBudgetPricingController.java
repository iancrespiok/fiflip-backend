package com.fiflip.backend.budget.infrastructure;

import com.fiflip.backend.budget.application.BudgetBreakdown;
import com.fiflip.backend.budget.application.BudgetCalculationUseCases;
import com.fiflip.backend.budget.application.BudgetMethodology;
import com.fiflip.backend.budget.application.BudgetResult;
import com.fiflip.backend.budget.application.PriceUpdateCommand;
import com.fiflip.backend.budget.application.PricingUseCases;
import com.fiflip.backend.budget.application.RoomInput;
import com.fiflip.backend.budget.domain.PricingItem;
import com.fiflip.backend.budget.infrastructure.BudgetPricingController.CalculateRequest;
import com.fiflip.backend.budget.infrastructure.BudgetPricingController.CalculateResponse;
import com.fiflip.backend.budget.infrastructure.BudgetPricingController.RoomRequest;
import com.fiflip.backend.budget.infrastructure.BudgetPricingController.RoomResult;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/budget")
public class AdminBudgetPricingController {

    private final PricingUseCases pricingUseCases;
    private final BudgetCalculationUseCases budgetCalculationUseCases;

    public AdminBudgetPricingController(PricingUseCases pricingUseCases, BudgetCalculationUseCases budgetCalculationUseCases) {
        this.pricingUseCases = pricingUseCases;
        this.budgetCalculationUseCases = budgetCalculationUseCases;
    }

    @GetMapping("/pricing")
    public List<PricingItem> pricing() {
        return pricingUseCases.listPricing();
    }

    public record PriceUpdateRequest(@NotBlank String key, double price) {
        PriceUpdateCommand toCommand() {
            return new PriceUpdateCommand(key, price);
        }
    }

    public record PricingUpdateRequest(@NotEmpty List<PriceUpdateRequest> items) {
    }

    @PutMapping("/pricing")
    public ResponseEntity<List<PricingItem>> updatePricing(@Valid @RequestBody PricingUpdateRequest request) {
        List<PriceUpdateCommand> commands = request.items().stream().map(PriceUpdateRequest::toCommand).toList();
        return ResponseEntity.ok(pricingUseCases.updatePrices(commands));
    }

    // Same request/response as the public /api/budget/calculate, but without the margin.
    @PostMapping("/calculate-cost")
    public CalculateResponse calculateCost(@Valid @RequestBody CalculateRequest request) {
        List<RoomInput> rooms = request.rooms().stream().map(RoomRequest::toInput).toList();
        BudgetResult result = budgetCalculationUseCases.calculateCost(rooms);
        return new CalculateResponse(result.total(), result.roomTotals().stream().map(RoomResult::new).toList());
    }

    // Fórmula y claves de precio de cada ítem, para la pestaña "Cómo se calcula".
    @GetMapping("/methodology")
    public BudgetMethodology methodology() {
        return budgetCalculationUseCases.methodology();
    }

    // Costo de cada ítem (rubro, material y mano de obra), para el resumen por rubro de "Generar presupuesto".
    @PostMapping("/breakdown")
    public BudgetBreakdown breakdown(@Valid @RequestBody CalculateRequest request) {
        List<RoomInput> rooms = request.rooms().stream().map(RoomRequest::toInput).toList();
        return budgetCalculationUseCases.breakdown(rooms);
    }
}
