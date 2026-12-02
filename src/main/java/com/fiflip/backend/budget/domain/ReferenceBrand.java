package com.fiflip.backend.budget.domain;

/**
 * Marcas de referencia de un tipo de material (cerámicos, griferías, sanitarios...), en texto libre
 * ("Ferrum, Roca"). Salen entre paréntesis en el PDF del presupuesto, en cada tarea que usa ese
 * material. Vacío = no se muestra nada.
 */
public record ReferenceBrand(String key, String label, int position, String brands) {

    public static final int MAX_BRANDS_LENGTH = 200;

    public ReferenceBrand withBrands(String newBrands) {
        return new ReferenceBrand(key, label, position, newBrands == null ? "" : newBrands.trim());
    }
}
