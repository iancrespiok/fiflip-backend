package com.fiflip.backend.finance.infrastructure;

import com.fiflip.backend.finance.application.FinanceRepository;
import com.fiflip.backend.finance.domain.CapitalMovement;
import com.fiflip.backend.finance.domain.FinanceOperation;
import com.fiflip.backend.finance.domain.Partner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Component
public class JpaFinanceRepository implements FinanceRepository {

    private final FinanceOperationJpaRepository operations;
    private final PartnerJpaRepository partners;
    private final CapitalMovementJpaRepository capitalMovements;

    public JpaFinanceRepository(FinanceOperationJpaRepository operations, PartnerJpaRepository partners,
                                CapitalMovementJpaRepository capitalMovements) {
        this.operations = operations;
        this.partners = partners;
        this.capitalMovements = capitalMovements;
    }

    @Override
    public List<FinanceOperation> findAllOperations() {
        return operations.findAllByOrderByUpdatedAtDesc().stream().map(JpaFinanceRepository::toDomain).toList();
    }

    @Override
    public Optional<FinanceOperation> findOperation(Long id) {
        return operations.findById(id).map(JpaFinanceRepository::toDomain);
    }

    @Override
    public FinanceOperation saveOperation(FinanceOperation op) {
        String memberIds = op.memberIds().stream().map(String::valueOf).collect(Collectors.joining(","));
        return toDomain(operations.save(new FinanceOperationJpaEntity(op.id(), op.type(), op.name(), op.status(),
                memberIds, op.data(), op.createdAt(), op.updatedAt())));
    }

    @Override
    public boolean deleteOperation(Long id) {
        if (!operations.existsById(id)) {
            return false;
        }
        operations.deleteById(id);
        return true;
    }

    @Override
    public List<Partner> findAllPartners() {
        return partners.findAllByOrderByNameAsc().stream().map(JpaFinanceRepository::toDomain).toList();
    }

    @Override
    public Optional<Partner> findPartner(Long id) {
        return id == null ? Optional.empty() : partners.findById(id).map(JpaFinanceRepository::toDomain);
    }

    @Override
    public Optional<Partner> findPartnerByEmail(String email) {
        return partners.findFirstByEmail(email).map(JpaFinanceRepository::toDomain);
    }

    @Override
    public Partner savePartner(Partner p) {
        return toDomain(partners.save(new PartnerJpaEntity(p.id(), p.name(), p.kind(), p.email(), p.notes(), p.active())));
    }

    @Override
    public boolean deletePartner(Long id) {
        if (!partners.existsById(id)) {
            return false;
        }
        partners.deleteById(id);
        return true;
    }

    @Override
    public List<CapitalMovement> findAllCapitalMovements() {
        return capitalMovements.findAllByOrderByDateDescIdDesc().stream().map(JpaFinanceRepository::toDomain).toList();
    }

    @Override
    public Optional<CapitalMovement> findCapitalMovement(Long id) {
        return capitalMovements.findById(id).map(JpaFinanceRepository::toDomain);
    }

    @Override
    public CapitalMovement saveCapitalMovement(CapitalMovement m) {
        return toDomain(capitalMovements.save(new CapitalMovementJpaEntity(m.id(), m.partnerId(), m.date(), m.type(),
                m.currency(), m.amount(), m.rate(), m.note())));
    }

    @Override
    public boolean deleteCapitalMovement(Long id) {
        if (!capitalMovements.existsById(id)) {
            return false;
        }
        capitalMovements.deleteById(id);
        return true;
    }

    @Override
    public boolean partnerHasCapitalMovements(Long partnerId) {
        return capitalMovements.existsByPartnerId(partnerId);
    }

    private static FinanceOperation toDomain(FinanceOperationJpaEntity e) {
        List<Long> memberIds = e.getMemberIds().isBlank()
                ? List.of()
                : Arrays.stream(e.getMemberIds().split(",")).map(Long::valueOf).toList();
        return new FinanceOperation(e.getId(), e.getType(), e.getName(), e.getStatus(), memberIds, e.getData(),
                e.getCreatedAt(), e.getUpdatedAt());
    }

    private static Partner toDomain(PartnerJpaEntity e) {
        return new Partner(e.getId(), e.getName(), e.getKind(), e.getEmail(), e.getNotes(), e.isActive());
    }

    private static CapitalMovement toDomain(CapitalMovementJpaEntity e) {
        return new CapitalMovement(e.getId(), e.getPartnerId(), e.getDate(), e.getType(), e.getCurrency(), e.getAmount(),
                e.getRate(), e.getNote());
    }
}
