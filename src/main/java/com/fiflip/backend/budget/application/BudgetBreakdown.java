package com.fiflip.backend.budget.application;

import java.util.List;

/**
 * Costo ítem por ítem (sin margen) de cada habitación, en el mismo orden que el pedido, más el
 * margen configurado en "Precios" para que el admin lo aplique o lo ajuste en el presupuesto.
 */
public record BudgetBreakdown(double marginPercent, List<List<ItemCost>> rooms) {

    public BudgetBreakdown {
        rooms = rooms.stream().map(List::copyOf).toList();
    }
}
