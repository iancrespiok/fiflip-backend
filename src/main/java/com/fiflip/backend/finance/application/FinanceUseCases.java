package com.fiflip.backend.finance.application;

import com.fiflip.backend.admin.application.Session;
import com.fiflip.backend.finance.domain.CapitalMovement;
import com.fiflip.backend.finance.domain.FinanceOperation;
import com.fiflip.backend.finance.domain.Partner;
import com.fiflip.backend.storage.UploadedFile;

import java.util.List;
import java.util.Optional;

/**
 * Permisos: el admin puede todo. Un socio ve todas las operaciones, los socios y el capital (el
 * resumen de capital es de toda la empresa) y carga movimientos (gastos/ingresos) en las operaciones
 * donde es socio; solo edita o borra los que cargó él. Un inversor ve solo las operaciones donde
 * invirtió y no cambia nada. Lo prohibido tira {@link FinanceExceptions.Forbidden}.
 */
public interface FinanceUseCases {

    List<FinanceOperation> listOperations(Session session);

    Optional<FinanceOperation> getOperation(Session session, Long id);

    FinanceOperation createOperation(Session session, OperationDetails details);

    Optional<FinanceOperation> updateOperation(Session session, Long id, OperationDetails details);

    boolean deleteOperation(Session session, Long id);

    // movement es el JSON de un movimiento; el backend le pone id y createdBy.
    Optional<FinanceOperation> addMovement(Session session, Long operationId, String movement);

    Optional<FinanceOperation> updateMovement(Session session, Long operationId, String movementId, String movement);

    Optional<FinanceOperation> deleteMovement(Session session, Long operationId, String movementId);

    // Le manda al cliente el mail de "recibimos tu pago" por un ingreso ya cargado y lo marca con
    // "notifiedAt". collected y remaining (USD) son opcionales: los calcula el frontend.
    Optional<FinanceOperation> notifyPayment(Session session, Long operationId, String movementId, Double collected, Double remaining);

    List<Partner> listPartners(Session session);

    Partner createPartner(Session session, PartnerDetails details);

    Optional<Partner> updatePartner(Session session, Long id, PartnerDetails details);

    boolean deletePartner(Session session, Long id);

    List<CapitalMovement> listCapitalMovements(Session session);

    CapitalMovement createCapitalMovement(Session session, CapitalMovementDetails details);

    Optional<CapitalMovement> updateCapitalMovement(Session session, Long id, CapitalMovementDetails details);

    boolean deleteCapitalMovement(Session session, Long id);

    String uploadReceipt(Session session, UploadedFile file);
}
