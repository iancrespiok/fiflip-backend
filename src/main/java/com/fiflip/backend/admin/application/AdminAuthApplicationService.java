package com.fiflip.backend.admin.application;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminAuthApplicationService implements AdminAuthUseCases {

    private static final long TOKEN_TTL_SECONDS = 24 * 60 * 60;
    private static final String HMAC_ALGO = "HmacSHA256";

    private final String adminPassword;
    private final String tokenSecret;
    private final Set<String> adminEmails;
    private final GoogleIdentityVerifier googleVerifier;
    private final AccountDirectory accounts;

    public AdminAuthApplicationService(
            @Value("${fiflip.admin.password}") String adminPassword,
            @Value("${fiflip.admin.token-secret}") String tokenSecret,
            @Value("${fiflip.admin.emails:}") String adminEmails,
            GoogleIdentityVerifier googleVerifier,
            AccountDirectory accounts) {
        this.adminPassword = adminPassword;
        this.tokenSecret = tokenSecret;
        this.adminEmails = Arrays.stream(adminEmails.split(","))
                .map(e -> e.trim().toLowerCase(Locale.ROOT))
                .filter(e -> !e.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
        this.googleVerifier = googleVerifier;
        this.accounts = accounts;
    }

    @Override
    public Optional<String> login(String password) {
        if (adminPassword.isBlank() || password == null || !password.equals(adminPassword)) {
            return Optional.empty();
        }
        return Optional.of(issueToken(Session.admin()));
    }

    @Override
    public GoogleLoginResult loginWithGoogle(String idToken) {
        Optional<String> email = googleVerifier.verifiedEmail(idToken).map(e -> e.toLowerCase(Locale.ROOT));
        if (email.isEmpty()) {
            return new GoogleLoginResult(GoogleLoginResult.Status.INVALID, null, null);
        }
        Optional<Session> session = adminEmails.contains(email.get())
                ? Optional.of(Session.admin())
                : accounts.findByEmail(email.get());
        return session
                .map(s -> new GoogleLoginResult(GoogleLoginResult.Status.OK, issueToken(s), s))
                .orElseGet(() -> new GoogleLoginResult(GoogleLoginResult.Status.NOT_REGISTERED, null, null));
    }

    // El payload es "vencimiento:rol:socio". Los tokens de antes (solo el vencimiento) eran todos del
    // admin, así que siguen valiendo como admin hasta que vencen.
    @Override
    public Optional<Session> authenticate(String token) {
        try {
            String raw = new String(Base64.getUrlDecoder().decode(token), StandardCharsets.UTF_8);
            String[] parts = raw.split("\\.", 2);
            if (parts.length != 2) {
                return Optional.empty();
            }
            String payload = parts[0];
            String expectedSignature = sign(payload);
            if (!MessageDigest.isEqual(parts[1].getBytes(StandardCharsets.UTF_8), expectedSignature.getBytes(StandardCharsets.UTF_8))) {
                return Optional.empty();
            }
            String[] fields = payload.split(":");
            if (Instant.now().getEpochSecond() >= Long.parseLong(fields[0])) {
                return Optional.empty();
            }
            if (fields.length == 1) {
                return Optional.of(Session.admin());
            }
            Session.Role role = Session.Role.valueOf(fields[1]);
            Long partnerId = fields.length > 2 && !fields[2].isEmpty() ? Long.valueOf(fields[2]) : null;
            if (role != Session.Role.ADMIN && partnerId == null) {
                return Optional.empty();
            }
            return Optional.of(new Session(role, partnerId));
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private String issueToken(Session session) {
        long expiresAt = Instant.now().getEpochSecond() + TOKEN_TTL_SECONDS;
        String payload = expiresAt + ":" + session.role() + ":" + (session.partnerId() == null ? "" : session.partnerId());
        String raw = payload + "." + sign(payload);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGO);
            mac.init(new SecretKeySpec(tokenSecret.getBytes(StandardCharsets.UTF_8), HMAC_ALGO));
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
