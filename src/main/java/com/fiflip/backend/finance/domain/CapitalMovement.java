package com.fiflip.backend.finance.domain;

import java.time.LocalDate;

/**
 * Aporte o retiro de capital de un socio. En pesos lleva la cotización del día ({@code rate}, pesos
 * por dólar), porque el capital se resume en dólares.
 */
public record CapitalMovement(
        Long id,
        Long partnerId,
        LocalDate date,
        String type,
        String currency,
        double amount,
        Double rate,
        String note
) {
    public static final String APORTE = "APORTE";
    public static final String RETIRO = "RETIRO";
}
