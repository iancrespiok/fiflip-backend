package com.fiflip.backend.finance.infrastructure;

import com.fiflip.backend.finance.application.FinanceExceptions;
import com.fiflip.backend.finance.application.PaymentNotice;
import com.fiflip.backend.finance.application.PaymentNotifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;

/**
 * Mail al cliente por la API HTTP de Resend (Railway bloquea SMTP). Para mandarle a cualquier dirección,
 * MAIL_FROM tiene que ser de un dominio verificado en Resend: con onboarding@resend.dev, Resend solo
 * entrega a la cuenta dueña y rechaza el resto (se le muestra el error al admin).
 */
@Service
public class ResendPaymentNotifier implements PaymentNotifier {

    private static final Logger log = LoggerFactory.getLogger(ResendPaymentNotifier.class);

    private final RestClient restClient;
    private final boolean configured;
    private final String fromAddress;
    private final String replyTo;

    public ResendPaymentNotifier(
            @Value("${fiflip.resend.api-key}") String resendApiKey,
            @Value("${fiflip.mail.from}") String fromAddress,
            @Value("${fiflip.mail.notify-to}") String replyTo) {
        this.restClient = RestClient.builder()
                .baseUrl("https://api.resend.com")
                .defaultHeader("Authorization", "Bearer " + resendApiKey)
                .build();
        this.configured = resendApiKey != null && !resendApiKey.isBlank();
        this.fromAddress = fromAddress;
        this.replyTo = replyTo;
    }

    @Override
    public void paymentReceived(PaymentNotice n) {
        if (!configured) {
            throw new FinanceExceptions.MailFailed("El envío de mails no está configurado (falta RESEND_API_KEY).");
        }
        StringBuilder body = new StringBuilder();
        body.append(n.clientName().isBlank() ? "Hola," : "Hola " + n.clientName() + ",").append("\n\n");
        body.append("Te confirmamos que recibimos tu pago de ").append(n.amount());
        if (!n.date().isBlank()) {
            body.append(" del ").append(n.date());
        }
        body.append(" por la obra de ").append(n.work()).append(".\n");
        if (!n.description().isBlank()) {
            body.append("Concepto: ").append(n.description()).append("\n");
        }
        if (n.collected() != null) {
            body.append("\nTotal pagado hasta hoy: ").append(n.collected()).append("\n");
        }
        if (n.remaining() != null) {
            body.append("Saldo pendiente: ").append(n.remaining()).append("\n");
        }
        body.append("\n¡Gracias!\nFiFlip\n");
        try {
            restClient.post()
                    .uri("/emails")
                    .body(Map.of(
                            "from", fromAddress,
                            "to", new String[] { n.to() },
                            "reply_to", replyTo,
                            "subject", "FiFlip — Recibimos tu pago",
                            "text", body.toString()))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            log.error("Resend rechazó el aviso de pago: {}", e.getResponseBodyAsString());
            throw new FinanceExceptions.MailFailed("No pudimos mandar el mail: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("No se pudo mandar el aviso de pago", e);
            throw new FinanceExceptions.MailFailed("No pudimos mandar el mail. Probá de nuevo más tarde.");
        }
    }
}
