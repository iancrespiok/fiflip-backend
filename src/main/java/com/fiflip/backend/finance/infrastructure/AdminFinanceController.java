package com.fiflip.backend.finance.infrastructure;

import com.fiflip.backend.admin.application.Session;
import com.fiflip.backend.admin.infrastructure.AdminAuthInterceptor;
import com.fiflip.backend.finance.application.FinanceExceptions;
import com.fiflip.backend.finance.application.FinanceUseCases;
import com.fiflip.backend.finance.domain.CapitalMovement;
import com.fiflip.backend.finance.domain.FinanceOperation;
import com.fiflip.backend.finance.domain.Partner;
import com.fiflip.backend.storage.UploadedFile;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Pestaña "Gestión": flips, refacciones, socios, inversores y capital. Las operaciones viajan con su
 * JSON completo (también en el listado): son pocas y el resumen de capital necesita todas.
 */
@RestController
@RequestMapping("/api/admin/finance")
public class AdminFinanceController {

    private final FinanceUseCases finance;

    public AdminFinanceController(FinanceUseCases finance) {
        this.finance = finance;
    }

    private static Session session(HttpServletRequest request) {
        return AdminAuthInterceptor.sessionOf(request);
    }

    // --- Operaciones ---

    @GetMapping("/operations")
    public List<FinanceOperation> listOperations(HttpServletRequest request) {
        return finance.listOperations(session(request));
    }

    @GetMapping("/operations/{id}")
    public ResponseEntity<FinanceOperation> getOperation(HttpServletRequest request, @PathVariable Long id) {
        return ok(finance.getOperation(session(request), id));
    }

    @PostMapping("/operations")
    public FinanceOperation createOperation(HttpServletRequest request, @Valid @RequestBody OperationRequest body) {
        return finance.createOperation(session(request), body.toDetails());
    }

    @PutMapping("/operations/{id}")
    public ResponseEntity<FinanceOperation> updateOperation(HttpServletRequest request, @PathVariable Long id,
                                                            @Valid @RequestBody OperationRequest body) {
        return ok(finance.updateOperation(session(request), id, body.toDetails()));
    }

    @DeleteMapping("/operations/{id}")
    public ResponseEntity<Void> deleteOperation(HttpServletRequest request, @PathVariable Long id) {
        return deleted(finance.deleteOperation(session(request), id));
    }

    // El cuerpo es el JSON del movimiento tal cual (el backend no lo interpreta salvo id y createdBy).
    @PostMapping("/operations/{id}/movements")
    public ResponseEntity<FinanceOperation> addMovement(HttpServletRequest request, @PathVariable Long id,
                                                        @RequestBody String movement) {
        return ok(finance.addMovement(session(request), id, movement));
    }

    @PutMapping("/operations/{id}/movements/{movementId}")
    public ResponseEntity<FinanceOperation> updateMovement(HttpServletRequest request, @PathVariable Long id,
                                                           @PathVariable String movementId, @RequestBody String movement) {
        return ok(finance.updateMovement(session(request), id, movementId, movement));
    }

    @DeleteMapping("/operations/{id}/movements/{movementId}")
    public ResponseEntity<FinanceOperation> deleteMovement(HttpServletRequest request, @PathVariable Long id,
                                                           @PathVariable String movementId) {
        return ok(finance.deleteMovement(session(request), id, movementId));
    }

    // Mail al cliente: "recibimos tu pago". collected y remaining (USD) son opcionales.
    public record PaymentNoticeRequest(Double collected, Double remaining) {
    }

    @PostMapping("/operations/{id}/movements/{movementId}/notify")
    public ResponseEntity<FinanceOperation> notifyPayment(HttpServletRequest request, @PathVariable Long id,
                                                          @PathVariable String movementId,
                                                          @RequestBody(required = false) PaymentNoticeRequest body) {
        PaymentNoticeRequest b = body == null ? new PaymentNoticeRequest(null, null) : body;
        return ok(finance.notifyPayment(session(request), id, movementId, b.collected(), b.remaining()));
    }

    // --- Socios e inversores ---

    @GetMapping("/partners")
    public List<Partner> listPartners(HttpServletRequest request) {
        return finance.listPartners(session(request));
    }

    @PostMapping("/partners")
    public Partner createPartner(HttpServletRequest request, @Valid @RequestBody PartnerRequest body) {
        return finance.createPartner(session(request), body.toDetails());
    }

    @PutMapping("/partners/{id}")
    public ResponseEntity<Partner> updatePartner(HttpServletRequest request, @PathVariable Long id,
                                                 @Valid @RequestBody PartnerRequest body) {
        return ok(finance.updatePartner(session(request), id, body.toDetails()));
    }

    @DeleteMapping("/partners/{id}")
    public ResponseEntity<Void> deletePartner(HttpServletRequest request, @PathVariable Long id) {
        return deleted(finance.deletePartner(session(request), id));
    }

    // --- Capital ---

    @GetMapping("/capital-movements")
    public List<CapitalMovement> listCapitalMovements(HttpServletRequest request) {
        return finance.listCapitalMovements(session(request));
    }

    @PostMapping("/capital-movements")
    public CapitalMovement createCapitalMovement(HttpServletRequest request, @Valid @RequestBody CapitalMovementRequest body) {
        return finance.createCapitalMovement(session(request), body.toDetails());
    }

    @PutMapping("/capital-movements/{id}")
    public ResponseEntity<CapitalMovement> updateCapitalMovement(HttpServletRequest request, @PathVariable Long id,
                                                                 @Valid @RequestBody CapitalMovementRequest body) {
        return ok(finance.updateCapitalMovement(session(request), id, body.toDetails()));
    }

    @DeleteMapping("/capital-movements/{id}")
    public ResponseEntity<Void> deleteCapitalMovement(HttpServletRequest request, @PathVariable Long id) {
        return deleted(finance.deleteCapitalMovement(session(request), id));
    }

    // --- Comprobantes ---

    @PostMapping("/uploads")
    public Map<String, String> uploadReceipt(HttpServletRequest request, @RequestParam("file") MultipartFile file) throws IOException {
        UploadedFile uploaded = new UploadedFile(file.getBytes(), file.getOriginalFilename(), file.getContentType());
        return Map.of("url", finance.uploadReceipt(session(request), uploaded));
    }

    // --- Errores ---

    @ExceptionHandler(FinanceExceptions.Forbidden.class)
    public ResponseEntity<Map<String, String>> forbidden(FinanceExceptions.Forbidden e) {
        return ResponseEntity.status(403).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(FinanceExceptions.Conflict.class)
    public ResponseEntity<Map<String, String>> conflict(FinanceExceptions.Conflict e) {
        return ResponseEntity.status(409).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(FinanceExceptions.BadRequest.class)
    public ResponseEntity<Map<String, String>> badRequest(FinanceExceptions.BadRequest e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(FinanceExceptions.MailFailed.class)
    public ResponseEntity<Map<String, String>> mailFailed(FinanceExceptions.MailFailed e) {
        return ResponseEntity.status(502).body(Map.of("error", e.getMessage()));
    }

    private static <T> ResponseEntity<T> ok(Optional<T> value) {
        return value.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    private static ResponseEntity<Void> deleted(boolean deleted) {
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
