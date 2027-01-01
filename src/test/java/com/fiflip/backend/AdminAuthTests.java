package com.fiflip.backend;

import com.fiflip.backend.admin.application.AdminAuthUseCases;
import com.fiflip.backend.admin.application.AdminAuthUseCases.GoogleLoginResult.Status;
import com.fiflip.backend.admin.application.GoogleIdentityVerifier;
import com.fiflip.backend.admin.application.Session;
import com.fiflip.backend.finance.application.FinanceUseCases;
import com.fiflip.backend.finance.application.PartnerDetails;
import com.fiflip.backend.finance.domain.Partner;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth;MODE=PostgreSQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "fiflip.admin.password=clave",
        "fiflip.admin.token-secret=test-secret",
        "fiflip.admin.emails=Jefe@mail.com"
})
class AdminAuthTests {

    // "Google" acepta cualquier token de la forma "ok:<email>".
    @TestConfiguration
    static class FakeGoogle {
        @Bean
        @Primary
        GoogleIdentityVerifier fakeGoogleVerifier() {
            return idToken -> idToken.startsWith("ok:") ? Optional.of(idToken.substring(3)) : Optional.empty();
        }
    }

    @Autowired
    private AdminAuthUseCases auth;

    @Autowired
    private FinanceUseCases finance;

    @Test
    void passwordAndGoogleAccountsGetTheirRole() {
        String adminToken = auth.login("clave").orElseThrow();
        assertEquals(Optional.of(Session.admin()), auth.authenticate(adminToken));
        assertTrue(auth.login("otra").isEmpty());

        assertEquals(Session.Role.ADMIN, auth.loginWithGoogle("ok:jefe@MAIL.com").session().role());
        assertEquals(Status.INVALID, auth.loginWithGoogle("trucho").status());
        assertEquals(Status.NOT_REGISTERED, auth.loginWithGoogle("ok:nadie@mail.com").status());

        Partner socia = finance.createPartner(Session.admin(), new PartnerDetails("Socia", Partner.SOCIO, "socia@mail.com", null, true));
        var login = auth.loginWithGoogle("ok:socia@mail.com");
        assertEquals(new Session(Session.Role.SOCIO, socia.id()), auth.authenticate(login.token()).orElseThrow());

        finance.updatePartner(Session.admin(), socia.id(), new PartnerDetails("Socia", Partner.SOCIO, "socia@mail.com", null, false));
        assertEquals(Status.NOT_REGISTERED, auth.loginWithGoogle("ok:socia@mail.com").status());

        Partner inv = finance.createPartner(Session.admin(), new PartnerDetails("Inv", Partner.INVERSOR, "inv@mail.com", null, true));
        assertEquals(new Session(Session.Role.INVERSOR, inv.id()), auth.loginWithGoogle("ok:inv@mail.com").session());

        // Los tokens de antes (solo vencimiento) eran del admin y siguen andando; uno adulterado, no.
        assertEquals(Optional.of(Session.admin()), auth.authenticate(oldStyleToken()));
        String raw = new String(Base64.getUrlDecoder().decode(login.token()), StandardCharsets.UTF_8);
        String forged = Base64.getUrlEncoder().withoutPadding().encodeToString(raw.replace(":SOCIO:", ":ADMIN:").getBytes(StandardCharsets.UTF_8));
        assertTrue(auth.authenticate(forged).isEmpty());
    }

    private static String oldStyleToken() {
        try {
            String payload = String.valueOf(Instant.now().getEpochSecond() + 3600);
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec("test-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String sig = Base64.getUrlEncoder().withoutPadding().encodeToString(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
            return Base64.getUrlEncoder().withoutPadding().encodeToString((payload + "." + sig).getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
