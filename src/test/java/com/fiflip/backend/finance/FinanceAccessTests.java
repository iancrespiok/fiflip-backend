package com.fiflip.backend.finance;

import com.fiflip.backend.admin.application.Session;
import com.fiflip.backend.finance.application.CapitalMovementDetails;
import com.fiflip.backend.finance.application.FinanceExceptions;
import com.fiflip.backend.finance.application.FinanceUseCases;
import com.fiflip.backend.finance.application.OperationDetails;
import com.fiflip.backend.finance.application.PartnerDetails;
import com.fiflip.backend.finance.domain.FinanceOperation;
import com.fiflip.backend.finance.domain.Partner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:finance;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class FinanceAccessTests {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final Session ADMIN = Session.admin();

    @Autowired
    private FinanceUseCases finance;

    @Test
    void eachRoleSeesAndChangesOnlyWhatItShould() {
        Partner ana = finance.createPartner(ADMIN, new PartnerDetails("Ana", Partner.SOCIO, "Ana@Mail.com ", null, true));
        Partner beto = finance.createPartner(ADMIN, new PartnerDetails("Beto", Partner.SOCIO, "beto@mail.com", null, true));
        Partner inv = finance.createPartner(ADMIN, new PartnerDetails("Inversor", Partner.INVERSOR, "inv@mail.com", null, true));
        assertEquals("ana@mail.com", ana.email());
        assertThrows(FinanceExceptions.Conflict.class,
                () -> finance.createPartner(ADMIN, new PartnerDetails("Otra", Partner.SOCIO, "ANA@mail.com", null, true)));

        Session anaSession = new Session(Session.Role.SOCIO, ana.id());
        Session betoSession = new Session(Session.Role.SOCIO, beto.id());
        Session invSession = new Session(Session.Role.INVERSOR, inv.id());

        FinanceOperation flip = finance.createOperation(ADMIN, new OperationDetails(FinanceOperation.FLIP, "Belaustegui", "EN_OBRA",
                List.of(ana.id(), inv.id()), "{\"projection\":{\"purchasePrice\":75000},\"movements\":[]}", null));
        finance.createOperation(ADMIN, new OperationDetails(FinanceOperation.REFACCION, "Amenábar", "EN_OBRA",
                List.of(beto.id()), "{\"movements\":[]}", null));

        // Los socios ven todo (el capital es de toda la empresa); el inversor, solo donde invirtió.
        assertEquals(2, finance.listOperations(betoSession).size());
        assertEquals(List.of("Belaustegui"), finance.listOperations(invSession).stream().map(FinanceOperation::name).toList());
        assertEquals(List.of(inv.id()), finance.listPartners(invSession).stream().map(Partner::id).toList());

        // Carga de movimientos: solo socios de esa operación, y cada uno edita lo suyo.
        FinanceOperation afterAna = finance.addMovement(anaSession, flip.id(), "{\"kind\":\"EXPENSE\",\"amount\":100,\"createdBy\":999}").orElseThrow();
        JsonNode anaMovement = movements(afterAna).get(0);
        assertEquals(ana.id(), anaMovement.get("createdBy").asLong());
        String anaMovementId = anaMovement.get("id").asString();

        assertThrows(FinanceExceptions.Forbidden.class, () -> finance.addMovement(betoSession, flip.id(), "{\"amount\":1}"));
        assertThrows(FinanceExceptions.Forbidden.class, () -> finance.addMovement(invSession, flip.id(), "{\"amount\":1}"));

        FinanceOperation edited = finance.updateMovement(anaSession, flip.id(), anaMovementId, "{\"kind\":\"EXPENSE\",\"amount\":150}").orElseThrow();
        assertEquals(150, movements(edited).get(0).get("amount").asInt());
        assertEquals(ana.id(), movements(edited).get(0).get("createdBy").asLong());

        FinanceOperation withAdmin = finance.addMovement(ADMIN, flip.id(), "{\"kind\":\"INCOME\",\"amount\":10}").orElseThrow();
        String adminMovementId = movements(withAdmin).get(1).get("id").asString();
        assertThrows(FinanceExceptions.Forbidden.class, () -> finance.deleteMovement(anaSession, flip.id(), adminMovementId));

        // El admin guarda la operación entera: si un socio cargó algo en el medio, no lo pisa.
        assertThrows(FinanceExceptions.Conflict.class, () -> finance.updateOperation(ADMIN, flip.id(),
                new OperationDetails(FinanceOperation.FLIP, "Belaustegui", "EN_VENTA", List.of(ana.id()), "{\"movements\":[]}", flip.updatedAt())));

        // Con el updatedAt al día sí guarda, y no puede reasignar quién cargó cada movimiento.
        String tampered = "{\"movements\":[{\"id\":\"" + anaMovementId + "\",\"amount\":150,\"createdBy\":" + beto.id() + "},{\"amount\":5}]}";
        FinanceOperation saved = finance.updateOperation(ADMIN, flip.id(), new OperationDetails(FinanceOperation.FLIP, "Belaustegui",
                "EN_VENTA", List.of(ana.id(), inv.id()), tampered, withAdmin.updatedAt())).orElseThrow();
        assertEquals(ana.id(), movements(saved).get(0).get("createdBy").asLong());
        assertTrue(movements(saved).get(1).get("createdBy").isNull());
        assertTrue(!movements(saved).get(1).get("id").asString().isBlank());
        assertEquals(saved.updatedAt(), finance.getOperation(ADMIN, flip.id()).orElseThrow().updatedAt());

        // Solo el admin crea operaciones y mueve capital; el inversor no ve el capital.
        assertThrows(FinanceExceptions.Forbidden.class, () -> finance.createOperation(anaSession,
                new OperationDetails(FinanceOperation.FLIP, "X", "RESERVADA", List.of(), "{}", null)));
        finance.createCapitalMovement(ADMIN, new CapitalMovementDetails(ana.id(), LocalDate.of(2026, 8, 1), "APORTE", "USD", 50000, null, null));
        assertEquals(1, finance.listCapitalMovements(betoSession).size());
        assertEquals(0, finance.listCapitalMovements(invSession).size());
        assertThrows(FinanceExceptions.Forbidden.class, () -> finance.createCapitalMovement(anaSession,
                new CapitalMovementDetails(ana.id(), LocalDate.now(), "RETIRO", "USD", 1, null, null)));

        // Un socio con capital no se borra (se desactiva).
        assertThrows(FinanceExceptions.Conflict.class, () -> finance.deletePartner(ADMIN, ana.id()));
        assertTrue(finance.deletePartner(ADMIN, beto.id()));
    }

    private static JsonNode movements(FinanceOperation op) {
        return JSON.readTree(op.data()).get("movements");
    }
}
