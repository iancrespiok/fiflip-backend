package com.fiflip.backend.admin.infrastructure;

import com.fiflip.backend.admin.application.GoogleIdentityVerifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Valida el ID token de Google con el endpoint tokeninfo (Google chequea firma y vencimiento) y
 * después controla que sea para nuestro client id y que el email esté verificado. Hay un login por
 * sesión de 24 h, así que el pedido extra a Google no pesa y evita sumar una librería de JWT.
 */
@Component
public class GoogleTokenInfoVerifier implements GoogleIdentityVerifier {

    private static final Logger log = LoggerFactory.getLogger(GoogleTokenInfoVerifier.class);
    private static final Set<String> ISSUERS = Set.of("accounts.google.com", "https://accounts.google.com");

    private final RestClient restClient = RestClient.builder().baseUrl("https://oauth2.googleapis.com").build();
    private final String clientId;

    public GoogleTokenInfoVerifier(@Value("${fiflip.google.client-id:}") String clientId) {
        this.clientId = clientId;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Optional<String> verifiedEmail(String idToken) {
        if (clientId.isBlank() || idToken == null || idToken.isBlank()) {
            return Optional.empty();
        }
        try {
            Map<String, Object> info = restClient.get()
                    .uri(uri -> uri.path("/tokeninfo").queryParam("id_token", idToken).build())
                    .retrieve()
                    .body(Map.class);
            if (info == null
                    || !clientId.equals(info.get("aud"))
                    || !ISSUERS.contains(String.valueOf(info.get("iss")))
                    || !"true".equals(String.valueOf(info.get("email_verified")))
                    || !(info.get("email") instanceof String email)) {
                return Optional.empty();
            }
            return Optional.of(email);
        } catch (RestClientException e) {
            log.info("Token de Google rechazado: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
