package com.fiflip.backend.finance.infrastructure;

import com.fiflip.backend.finance.application.CapitalMovementDetails;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CapitalMovementRequest(
        @NotNull Long partnerId,
        @NotNull LocalDate date,
        @NotBlank @Pattern(regexp = "APORTE|RETIRO") String type,
        @NotBlank @Pattern(regexp = "ARS|USD") String currency,
        @Positive double amount,
        @Positive Double rate,
        @Size(max = 500) String note) {

    // En pesos hace falta la cotización para pasarlo a dólares.
    @AssertTrue(message = "Un movimiento en pesos necesita la cotización")
    boolean isRatePresentForPesos() {
        return !"ARS".equals(currency) || rate != null;
    }

    CapitalMovementDetails toDetails() {
        return new CapitalMovementDetails(partnerId, date, type, currency, amount, rate, note);
    }
}
