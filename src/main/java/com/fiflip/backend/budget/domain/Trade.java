package com.fiflip.backend.budget.domain;

/**
 * Rubro de obra al que pertenece cada ítem, para el resumen por rubro del admin. No se guarda
 * en ninguna columna (los presupuestos guardados lo llevan dentro de su JSON), así que sumar un
 * valor no tiene el problema del CHECK constraint de los enums persistidos.
 */
public enum Trade {
    ALBANILERIA,
    PINTURA,
    DURLOCK,
    ELECTRICIDAD,
    PLOMERIA,
    GRIFERIA,
    ABERTURAS,
    CARPINTERIA,
    MESADAS,
    ELECTRODOMESTICOS,
    OTROS
}
