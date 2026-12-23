package com.fiflip.backend.finance.application;

import java.time.Instant;
import java.util.List;

// expectedUpdatedAt: el updatedAt que tenía la operación al abrirla; si cambió (un socio cargó un
// movimiento en el medio), el guardado se rechaza en vez de pisarlo. Null al crear.
public record OperationDetails(String type, String name, String status, List<Long> memberIds, String data,
                               Instant expectedUpdatedAt) {
}
