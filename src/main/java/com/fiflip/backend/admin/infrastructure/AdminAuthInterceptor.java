package com.fiflip.backend.admin.infrastructure;

import com.fiflip.backend.admin.application.AdminAuthUseCases;
import com.fiflip.backend.admin.application.Session;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Optional;

@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    private static final String SESSION_ATTRIBUTE = "fiflip.session";

    private final AdminAuthUseCases adminAuthUseCases;

    public AdminAuthInterceptor(AdminAuthUseCases adminAuthUseCases) {
        this.adminAuthUseCases = adminAuthUseCases;
    }

    public static Session sessionOf(HttpServletRequest request) {
        return (Session) request.getAttribute(SESSION_ATTRIBUTE);
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String auth = request.getHeader("Authorization");
        String token = (auth != null && auth.startsWith("Bearer ")) ? auth.substring(7) : null;
        Optional<Session> session = token == null ? Optional.empty() : adminAuthUseCases.authenticate(token);
        if (session.isEmpty()) {
            return reject(response, HttpServletResponse.SC_UNAUTHORIZED, "No autorizado");
        }
        // Socios e inversores solo usan "Gestión"; lo que pueden hacer adentro lo decide cada endpoint.
        String path = request.getRequestURI();
        if (!session.get().isAdmin() && !path.startsWith("/api/admin/finance/") && !path.equals("/api/admin/me")) {
            return reject(response, HttpServletResponse.SC_FORBIDDEN, "Sin permiso");
        }
        request.setAttribute(SESSION_ATTRIBUTE, session.get());
        return true;
    }

    private static boolean reject(HttpServletResponse response, int status, String error) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"" + error + "\"}");
        return false;
    }
}
