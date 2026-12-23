package com.fiflip.backend.finance.infrastructure;

import com.fiflip.backend.admin.application.AccountDirectory;
import com.fiflip.backend.admin.application.Session;
import com.fiflip.backend.finance.application.FinanceRepository;
import com.fiflip.backend.finance.domain.Partner;
import org.springframework.stereotype.Component;

import java.util.Optional;

// Un socio o inversor activo con ese email entra con su rol; uno desactivado ya no entra.
@Component
public class PartnerAccountDirectory implements AccountDirectory {

    private final FinanceRepository repository;

    public PartnerAccountDirectory(FinanceRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Session> findByEmail(String email) {
        return repository.findPartnerByEmail(email)
                .filter(Partner::active)
                .map(p -> new Session(Partner.INVERSOR.equals(p.kind()) ? Session.Role.INVERSOR : Session.Role.SOCIO, p.id()));
    }
}
