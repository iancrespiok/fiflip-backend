package com.fiflip.backend.finance.infrastructure;

import com.fiflip.backend.finance.application.OperationDetails;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public record OperationRequest(
        @NotBlank @Pattern(regexp = "FLIP|REFACCION") String type,
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 40) String status,
        @NotNull @Size(max = 50) List<@NotNull Long> memberIds,
        @NotBlank @Size(max = MAX_DATA_LENGTH) String data,
        Instant expectedUpdatedAt) {

    // Una operación con cientos de movimientos (cada uno con su comprobante) ocupa unos 100 KB.
    static final int MAX_DATA_LENGTH = 1_000_000;

    OperationDetails toDetails() {
        return new OperationDetails(type, name.trim(), status, memberIds.stream().distinct().toList(), data, expectedUpdatedAt);
    }
}
