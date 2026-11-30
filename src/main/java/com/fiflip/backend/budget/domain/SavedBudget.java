package com.fiflip.backend.budget.domain;

import java.time.Instant;

/**
 * Presupuesto armado en el admin ("Generar presupuesto"). {@code data} es el JSON completo del
 * editor (habitaciones, ítems adicionales, margen, cotización, el desglose calculado) y el backend
 * no lo interpreta: así el PDF descargado después muestra exactamente lo que se guardó, aunque los
 * precios de la calculadora cambien. {@code priceTotal} (en pesos, con margen) y {@code usdRate}
 * se guardan aparte solo para el listado.
 */
public record SavedBudget(
        Long id,
        String clientName,
        double priceTotal,
        Double usdRate,
        String data,
        Instant createdAt,
        Instant updatedAt
) {
    public static SavedBudget create(String clientName, double priceTotal, Double usdRate, String data) {
        Instant now = Instant.now();
        return new SavedBudget(null, clientName, priceTotal, usdRate, data, now, now);
    }

    // Igual que Project: un update nunca puede tocar id ni createdAt.
    public SavedBudget withUpdatedFields(String clientName, double priceTotal, Double usdRate, String data) {
        return new SavedBudget(id, clientName, priceTotal, usdRate, data, createdAt, Instant.now());
    }
}
