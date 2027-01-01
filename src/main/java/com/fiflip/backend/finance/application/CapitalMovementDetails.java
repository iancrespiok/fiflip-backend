package com.fiflip.backend.finance.application;

import java.time.LocalDate;

public record CapitalMovementDetails(Long partnerId, LocalDate date, String type, String currency, double amount,
                                     Double rate, String note) {
}
