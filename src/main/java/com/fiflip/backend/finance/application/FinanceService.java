package com.fiflip.backend.finance.application;

import com.fiflip.backend.admin.application.Session;
import com.fiflip.backend.admin.application.Session.Role;
import com.fiflip.backend.finance.domain.CapitalMovement;
import com.fiflip.backend.finance.domain.FinanceOperation;
import com.fiflip.backend.finance.domain.Partner;
import com.fiflip.backend.storage.ObjectStorage;
import com.fiflip.backend.storage.UploadedFile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class FinanceService implements FinanceUseCases {

    private final FinanceRepository repository;
    private final ObjectStorage objectStorage;
    private final PaymentNotifier paymentNotifier;

    public FinanceService(FinanceRepository repository, ObjectStorage objectStorage, PaymentNotifier paymentNotifier) {
        this.repository = repository;
        this.objectStorage = objectStorage;
        this.paymentNotifier = paymentNotifier;
    }

    // --- Operaciones ---

    @Override
    public List<FinanceOperation> listOperations(Session session) {
        return repository.findAllOperations().stream().filter(op -> canSee(session, op)).toList();
    }

    @Override
    public Optional<FinanceOperation> getOperation(Session session, Long id) {
        return repository.findOperation(id).filter(op -> canSee(session, op));
    }

    @Override
    public FinanceOperation createOperation(Session session, OperationDetails d) {
        requireAdmin(session);
        String data = MovementEditor.keepCreatedBy(null, d.data());
        return repository.saveOperation(FinanceOperation.create(d.type(), d.name(), d.status(), d.memberIds(), data));
    }

    @Override
    @Transactional
    public Optional<FinanceOperation> updateOperation(Session session, Long id, OperationDetails d) {
        requireAdmin(session);
        return repository.findOperation(id).map(existing -> {
            if (d.expectedUpdatedAt() != null && !d.expectedUpdatedAt().equals(existing.updatedAt())) {
                throw new FinanceExceptions.Conflict(
                        "Alguien cambió esta operación mientras la editabas (por ejemplo, un socio cargó un gasto). Recargala y volvé a hacer el cambio.");
            }
            String data = MovementEditor.keepCreatedBy(existing.data(), d.data());
            return repository.saveOperation(existing.withUpdatedFields(d.type(), d.name(), d.status(), d.memberIds(), data));
        });
    }

    @Override
    public boolean deleteOperation(Session session, Long id) {
        requireAdmin(session);
        return repository.deleteOperation(id);
    }

    // --- Movimientos de una operación (admin, o socio de esa operación) ---

    @Override
    @Transactional
    public Optional<FinanceOperation> addMovement(Session session, Long operationId, String movement) {
        return editableOperation(session, operationId)
                .map(op -> repository.saveOperation(op.withData(MovementEditor.add(op.data(), movement, session.partnerId()))));
    }

    @Override
    @Transactional
    public Optional<FinanceOperation> updateMovement(Session session, Long operationId, String movementId, String movement) {
        return editableOperation(session, operationId)
                .filter(op -> MovementEditor.exists(op.data(), movementId))
                .map(op -> {
                    requireOwnMovement(session, op, movementId);
                    return repository.saveOperation(op.withData(MovementEditor.replace(op.data(), movementId, movement)));
                });
    }

    @Override
    @Transactional
    public Optional<FinanceOperation> deleteMovement(Session session, Long operationId, String movementId) {
        return editableOperation(session, operationId)
                .filter(op -> MovementEditor.exists(op.data(), movementId))
                .map(op -> {
                    requireOwnMovement(session, op, movementId);
                    return repository.saveOperation(op.withData(MovementEditor.remove(op.data(), movementId)));
                });
    }

    @Override
    @Transactional
    public Optional<FinanceOperation> notifyPayment(Session session, Long operationId, String movementId, Double collected, Double remaining) {
        return editableOperation(session, operationId)
                .filter(op -> MovementEditor.exists(op.data(), movementId))
                .map(op -> {
                    String to = MovementEditor.text(op.data(), "clientEmail");
                    if (!EMAIL.matcher(to).matches()) {
                        throw new FinanceExceptions.BadRequest("Cargá un mail válido del cliente en \"Editar datos\".");
                    }
                    JsonNode m = MovementEditor.find(op.data(), movementId);
                    if (!"INCOME".equals(m.path("kind").asString(""))) {
                        throw new FinanceExceptions.BadRequest("Solo se avisa de los pagos (ingresos).");
                    }
                    String work = MovementEditor.text(op.data(), "address");
                    paymentNotifier.paymentReceived(new PaymentNotice(
                            to,
                            MovementEditor.text(op.data(), "client"),
                            work.isEmpty() ? op.name() : work,
                            Money.format(m.path("amount").asDouble(0), m.path("currency").asString("USD")),
                            Money.date(m.path("date").asString("")),
                            m.path("description").asString(""),
                            collected == null ? null : Money.format(collected, "USD"),
                            remaining == null ? null : Money.format(remaining, "USD")));
                    String data = MovementEditor.stamp(op.data(), movementId, "notifiedAt", Instant.now().toString());
                    return repository.saveOperation(op.withData(data));
                });
    }

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private Optional<FinanceOperation> editableOperation(Session session, Long operationId) {
        Optional<FinanceOperation> op = getOperation(session, operationId);
        op.ifPresent(o -> {
            if (!session.isAdmin() && !(session.role() == Role.SOCIO && o.hasMember(session.partnerId()))) {
                throw new FinanceExceptions.Forbidden("Solo los socios de esta operación pueden cargar movimientos.");
            }
        });
        return op;
    }

    private static void requireOwnMovement(Session session, FinanceOperation op, String movementId) {
        if (!session.isAdmin() && !session.partnerId().equals(MovementEditor.createdBy(op.data(), movementId))) {
            throw new FinanceExceptions.Forbidden("Solo podés cambiar los movimientos que cargaste vos.");
        }
    }

    // --- Socios e inversores ---

    @Override
    public List<Partner> listPartners(Session session) {
        List<Partner> all = repository.findAllPartners();
        if (session.role() == Role.INVERSOR) {
            return all.stream().filter(p -> p.id().equals(session.partnerId())).toList();
        }
        return all;
    }

    @Override
    public Partner createPartner(Session session, PartnerDetails d) {
        requireAdmin(session);
        String email = normalizeEmail(d.email());
        requireUniqueEmail(email, null);
        return repository.savePartner(new Partner(null, d.name(), d.kind(), email, d.notes(), d.active()));
    }

    @Override
    public Optional<Partner> updatePartner(Session session, Long id, PartnerDetails d) {
        requireAdmin(session);
        String email = normalizeEmail(d.email());
        requireUniqueEmail(email, id);
        return repository.findPartner(id)
                .map(existing -> repository.savePartner(new Partner(id, d.name(), d.kind(), email, d.notes(), d.active())));
    }

    // Uno con aportes o retiros no se borra (se desactiva): si no, el capital quedaría sin dueño.
    @Override
    public boolean deletePartner(Session session, Long id) {
        requireAdmin(session);
        if (repository.findPartner(id).isEmpty()) {
            return false;
        }
        if (repository.partnerHasCapitalMovements(id)) {
            throw new FinanceExceptions.Conflict("Tiene aportes o retiros cargados: desactivalo en vez de borrarlo.");
        }
        return repository.deletePartner(id);
    }

    private void requireUniqueEmail(String email, Long ownId) {
        if (email == null) {
            return;
        }
        repository.findPartnerByEmail(email)
                .filter(other -> !other.id().equals(ownId))
                .ifPresent(other -> {
                    throw new FinanceExceptions.Conflict("Ese email ya es de " + other.name() + ".");
                });
    }

    private static String normalizeEmail(String email) {
        return email == null || email.isBlank() ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    // --- Capital ---

    // Los inversores no ven el capital de la empresa (su plata está dentro de cada operación).
    @Override
    public List<CapitalMovement> listCapitalMovements(Session session) {
        return session.role() == Role.INVERSOR ? List.of() : repository.findAllCapitalMovements();
    }

    @Override
    public CapitalMovement createCapitalMovement(Session session, CapitalMovementDetails d) {
        requireAdmin(session);
        requirePartner(d.partnerId());
        return repository.saveCapitalMovement(toMovement(null, d));
    }

    @Override
    public Optional<CapitalMovement> updateCapitalMovement(Session session, Long id, CapitalMovementDetails d) {
        requireAdmin(session);
        requirePartner(d.partnerId());
        return repository.findCapitalMovement(id).map(existing -> repository.saveCapitalMovement(toMovement(id, d)));
    }

    @Override
    public boolean deleteCapitalMovement(Session session, Long id) {
        requireAdmin(session);
        return repository.deleteCapitalMovement(id);
    }

    private void requirePartner(Long partnerId) {
        if (repository.findPartner(partnerId).isEmpty()) {
            throw new FinanceExceptions.BadRequest("No existe ese socio.");
        }
    }

    private static CapitalMovement toMovement(Long id, CapitalMovementDetails d) {
        return new CapitalMovement(id, d.partnerId(), d.date(), d.type(), d.currency(), d.amount(), d.rate(), d.note());
    }

    // --- Comprobantes ---

    @Override
    public String uploadReceipt(Session session, UploadedFile file) {
        if (session.role() == Role.INVERSOR) {
            throw new FinanceExceptions.Forbidden("Sin permiso para subir comprobantes.");
        }
        return objectStorage.upload(file, "receipts");
    }

    // --- Permisos ---

    private static boolean canSee(Session session, FinanceOperation op) {
        return session.role() != Role.INVERSOR || op.hasMember(session.partnerId());
    }

    private static void requireAdmin(Session session) {
        if (!session.isAdmin()) {
            throw new FinanceExceptions.Forbidden("Solo el admin puede hacer eso.");
        }
    }
}
