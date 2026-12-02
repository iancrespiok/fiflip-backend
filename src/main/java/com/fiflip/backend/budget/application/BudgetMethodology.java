package com.fiflip.backend.budget.application;

import com.fiflip.backend.budget.domain.FloorType;
import com.fiflip.backend.budget.domain.ItemPricing;
import com.fiflip.backend.budget.domain.RoomType;
import com.fiflip.backend.budget.domain.Surface;
import com.fiflip.backend.budget.domain.Trade;

import java.util.List;
import java.util.Map;

/**
 * Cómo se calcula cada ítem del checklist, para la pestaña "Cómo se calcula" del admin. Sale del
 * mismo catálogo que usa el cálculo, así que no se puede desactualizar.
 */
public record BudgetMethodology(
        List<RoomMethodology> rooms,
        Map<FloorType, ItemMethodology> floors,
        double paintBucketCoverageM2,
        double puttyBucketCoverageM2,
        double primerCoverageM2) {

    public enum Formula {
        /** Precio fijo por habitación. */
        FIXED,
        /** Precio por m² × m² de piso (largo × ancho). */
        FLOOR_AREA,
        /** Precio por m² × m² de paredes (2 × (largo + ancho) × alto). */
        WALL_AREA,
        /** Baldes de pintura, enduido y fijador según rendimiento + mano de obra por m² pintado. */
        PAINT
    }

    /** materialKey/laborKey: claves de "Precios" (en PAINT, material es null: son los baldes). */
    public record ItemMethodology(String key, Trade trade, Formula formula, String materialKey, String laborKey, boolean includesCeiling) {

        static ItemMethodology of(String key, Trade trade, ItemPricing pricing) {
            return switch (pricing) {
                case ItemPricing.FixedSplit(String materialKey, String laborKey) ->
                        new ItemMethodology(key, trade, Formula.FIXED, materialKey, laborKey, false);
                case ItemPricing.AreaSplit(String materialKey, String laborKey, Surface surface) ->
                        new ItemMethodology(key, trade, surface == Surface.WALL ? Formula.WALL_AREA : Formula.FLOOR_AREA, materialKey, laborKey, false);
                case ItemPricing.Paint(boolean includesCeiling) ->
                        new ItemMethodology(key, trade, Formula.PAINT, null, "paint_labor_m2", includesCeiling);
            };
        }
    }

    public record RoomMethodology(RoomType type, List<ItemMethodology> items) {
    }
}
