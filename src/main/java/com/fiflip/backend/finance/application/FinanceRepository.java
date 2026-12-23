package com.fiflip.backend.finance.application;

import com.fiflip.backend.finance.domain.CapitalMovement;
import com.fiflip.backend.finance.domain.FinanceOperation;
import com.fiflip.backend.finance.domain.Partner;

import java.util.List;
import java.util.Optional;

public interface FinanceRepository {

    List<FinanceOperation> findAllOperations();

    Optional<FinanceOperation> findOperation(Long id);

    FinanceOperation saveOperation(FinanceOperation operation);

    boolean deleteOperation(Long id);

    List<Partner> findAllPartners();

    Optional<Partner> findPartner(Long id);

    Optional<Partner> findPartnerByEmail(String email);

    Partner savePartner(Partner partner);

    boolean deletePartner(Long id);

    List<CapitalMovement> findAllCapitalMovements();

    Optional<CapitalMovement> findCapitalMovement(Long id);

    CapitalMovement saveCapitalMovement(CapitalMovement movement);

    boolean deleteCapitalMovement(Long id);

    boolean partnerHasCapitalMovements(Long partnerId);
}
