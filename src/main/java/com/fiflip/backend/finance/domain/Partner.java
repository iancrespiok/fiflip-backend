package com.fiflip.backend.finance.domain;

/**
 * Socio de la empresa o inversor. Los socios tienen cuenta de capital (aportes y retiros) y un % de
 * cada operación; los inversores ponen plata en una operación puntual (se carga dentro de esa
 * operación) y cobran un % de su ganancia o un monto fijo. Con {@code email} (una cuenta de Google)
 * entran al admin a ver sus operaciones. Uno que ya no participa se desactiva en vez de borrarse, así
 * sus operaciones y movimientos viejos lo siguen nombrando, y ya no puede entrar.
 */
public record Partner(Long id, String name, String kind, String email, String notes, boolean active) {
    public static final String SOCIO = "SOCIO";
    public static final String INVERSOR = "INVERSOR";
}
