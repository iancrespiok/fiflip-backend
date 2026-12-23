package com.fiflip.backend.finance.infrastructure;

import com.fiflip.backend.finance.application.PartnerDetails;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PartnerRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Pattern(regexp = "SOCIO|INVERSOR") String kind,
        @Email @Size(max = 200) String email,
        @Size(max = 1000) String notes,
        boolean active) {

    PartnerDetails toDetails() {
        return new PartnerDetails(name.trim(), kind, email, notes, active);
    }
}
