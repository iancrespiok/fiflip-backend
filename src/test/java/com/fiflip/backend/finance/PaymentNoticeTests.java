package com.fiflip.backend.finance;

import com.fiflip.backend.admin.application.Session;
import com.fiflip.backend.finance.application.FinanceExceptions;
import com.fiflip.backend.finance.application.FinanceUseCases;
import com.fiflip.backend.finance.application.OperationDetails;
import com.fiflip.backend.finance.application.PartnerDetails;
import com.fiflip.backend.finance.application.PaymentNotice;
import com.fiflip.backend.finance.application.PaymentNotifier;
import com.fiflip.backend.finance.domain.FinanceOperation;
import com.fiflip.backend.finance.domain.Partner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:notice;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PaymentNoticeTests {

    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final Session ADMIN = Session.admin();
    private static final List<PaymentNotice> SENT = new ArrayList<>();

    @TestConfiguration
    static class RecordingNotifier {
        @Bean
        @Primary
        PaymentNotifier recordingPaymentNotifier() {
            return SENT::add;
        }
    }

    @Autowired
    private FinanceUseCases finance;

    @Test
    void sendsThePaymentNoticeAndStampsTheMovement() {
        Partner ana = finance.createPartner(ADMIN, new PartnerDetails("Ana", Partner.SOCIO, "ana@notice.com", null, true));
        Partner beto = finance.createPartner(ADMIN, new PartnerDetails("Beto", Partner.SOCIO, "beto@notice.com", null, true));
        FinanceOperation op = finance.createOperation(ADMIN, new OperationDetails(FinanceOperation.REFACCION, "Amenábar", "EN_OBRA",
                List.of(ana.id()), "{\"client\":\"Juan\",\"clientEmail\":\"juan@mail.com\",\"address\":\"Amenábar 1234\",\"movements\":[]}", null));
        Session anaSession = new Session(Session.Role.SOCIO, ana.id());
        FinanceOperation withPayment = finance.addMovement(anaSession, op.id(),
                "{\"kind\":\"INCOME\",\"amount\":2100,\"currency\":\"USD\",\"date\":\"2026-12-18\",\"description\":\"Pago semana 8\"}").orElseThrow();
        FinanceOperation withExpense = finance.addMovement(ADMIN, op.id(), "{\"kind\":\"EXPENSE\",\"amount\":5,\"currency\":\"USD\"}").orElseThrow();
        String paymentId = movements(withPayment).get(0).get("id").asString();
        String expenseId = movements(withExpense).get(1).get("id").asString();

        FinanceOperation notified = finance.notifyPayment(anaSession, op.id(), paymentId, 30362.4, 13038.6).orElseThrow();

        assertEquals(1, SENT.size());
        PaymentNotice n = SENT.get(0);
        assertEquals("juan@mail.com", n.to());
        assertEquals("US$2.100", n.amount());
        assertEquals("18/12/2026", n.date());
        assertEquals("Amenábar 1234", n.work());
        assertEquals("US$30.362", n.collected());
        assertEquals("US$13.039", n.remaining());
        assertFalse(movements(notified).get(0).get("notifiedAt").asString().isBlank());
        assertTrue(movements(notified).get(1).get("notifiedAt") == null);

        // Solo pagos, solo quien puede cargar movimientos ahí, y solo con mail de cliente.
        assertThrows(FinanceExceptions.BadRequest.class, () -> finance.notifyPayment(ADMIN, op.id(), expenseId, null, null));
        assertThrows(FinanceExceptions.Forbidden.class,
                () -> finance.notifyPayment(new Session(Session.Role.SOCIO, beto.id()), op.id(), paymentId, null, null));
        FinanceOperation noEmail = finance.createOperation(ADMIN, new OperationDetails(FinanceOperation.REFACCION, "Sin mail", "EN_OBRA",
                List.of(), "{\"movements\":[{\"id\":\"p1\",\"kind\":\"INCOME\",\"amount\":1}]}", null));
        assertThrows(FinanceExceptions.BadRequest.class, () -> finance.notifyPayment(ADMIN, noEmail.id(), "p1", null, null));
        assertTrue(finance.notifyPayment(ADMIN, op.id(), "no-existe", null, null).isEmpty());
        assertEquals(1, SENT.size());
    }

    private static JsonNode movements(FinanceOperation op) {
        return JSON.readTree(op.data()).get("movements");
    }
}
