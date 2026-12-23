package com.fiflip.backend.finance.domain;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Una operación de la pestaña "Gestión" del admin: un flip (compra, obra y venta de una propiedad)
 * o una refacción para un cliente. Como los presupuestos guardados, {@code data} es el JSON completo
 * del editor (proyección, movimientos, contratos de mano de obra, socios, inversores) y las cuentas
 * se hacen en el frontend; el backend solo toca la lista "movements" (para que un socio cargue sus
 * gastos sin poder cambiar el resto). {@code memberIds} son los socios e inversores de la operación,
 * aparte del JSON para decidir quién la ve. {@code type} y {@code status} van como texto (no enum)
 * para no depender de un CHECK constraint en Postgres.
 */
public record FinanceOperation(
        Long id,
        String type,
        String name,
        String status,
        List<Long> memberIds,
        String data,
        Instant createdAt,
        Instant updatedAt
) {
    public static final String FLIP = "FLIP";
    public static final String REFACCION = "REFACCION";

    public static FinanceOperation create(String type, String name, String status, List<Long> memberIds, String data) {
        Instant now = now();
        return new FinanceOperation(null, type, name, status, List.copyOf(memberIds), data, now, now);
    }

    // Un update nunca toca id ni createdAt.
    public FinanceOperation withUpdatedFields(String type, String name, String status, List<Long> memberIds, String data) {
        return new FinanceOperation(id, type, name, status, List.copyOf(memberIds), data, createdAt, now());
    }

    public FinanceOperation withData(String data) {
        return new FinanceOperation(id, type, name, status, memberIds, data, createdAt, now());
    }

    public boolean hasMember(Long partnerId) {
        return partnerId != null && memberIds.contains(partnerId);
    }

    // Al milisegundo: updatedAt sirve para detectar que otro guardó en el medio, y tiene que dar igual
    // después de pasar por Postgres (que guarda microsegundos) y por el JSON.
    private static Instant now() {
        return Instant.now().truncatedTo(ChronoUnit.MILLIS);
    }
}
