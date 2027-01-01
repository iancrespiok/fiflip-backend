package com.fiflip.backend.admin.infrastructure;

import com.fiflip.backend.admin.application.AdminAuthUseCases;
import com.fiflip.backend.admin.application.AdminAuthUseCases.GoogleLoginResult;
import com.fiflip.backend.admin.application.Session;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {

    private final AdminAuthUseCases adminAuthUseCases;

    public AdminAuthController(AdminAuthUseCases adminAuthUseCases) {
        this.adminAuthUseCases = adminAuthUseCases;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request) {
        return adminAuthUseCases.login(request.password())
                .map(token -> ResponseEntity.ok(Map.of("token", token)))
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("error", "Contraseña incorrecta")));
    }

    @PostMapping("/login/google")
    public ResponseEntity<Map<String, Object>> loginWithGoogle(@RequestBody GoogleLoginRequest request) {
        GoogleLoginResult result = adminAuthUseCases.loginWithGoogle(request.credential());
        return switch (result.status()) {
            case OK -> ResponseEntity.ok(sessionBody(result.session(), result.token()));
            case NOT_REGISTERED -> ResponseEntity.status(403).body(Map.of("error", "Esta cuenta de Google no tiene acceso."));
            case INVALID -> ResponseEntity.status(401).body(Map.of("error", "No pudimos validar la cuenta de Google."));
        };
    }

    // Para que el frontend sepa qué mostrar (admin completo o solo "Gestión").
    @GetMapping("/me")
    public Map<String, Object> me(HttpServletRequest request) {
        return sessionBody(AdminAuthInterceptor.sessionOf(request), null);
    }

    private static Map<String, Object> sessionBody(Session session, String token) {
        Map<String, Object> body = new HashMap<>();
        if (token != null) {
            body.put("token", token);
        }
        body.put("role", session.role().name());
        body.put("partnerId", session.partnerId());
        return body;
    }
}
