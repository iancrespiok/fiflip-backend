package com.fiflip.backend.budget.application;

import java.util.List;

public interface BudgetCalculationUseCases {
    BudgetResult calculate(List<RoomInput> rooms);

    /** Same as {@link #calculate} but without {@code margin_percent}: the real cost of the work. */
    BudgetResult calculateCost(List<RoomInput> rooms);

    /** Costo sin margen de cada ítem de cada habitación, con su rubro y material/mano de obra por separado. */
    BudgetBreakdown breakdown(List<RoomInput> rooms);

    /** Qué fórmula y qué precios usa cada ítem, por tipo de habitación. */
    BudgetMethodology methodology();
}
