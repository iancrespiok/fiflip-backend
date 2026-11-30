package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.Trade;

/** Costo sin margen de un ítem del checklist de una habitación, separado en material y mano de obra. */
public record ItemCost(String key, Trade trade, double material, double labor) {
}
