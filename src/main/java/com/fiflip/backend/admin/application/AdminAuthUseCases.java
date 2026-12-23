package com.fiflip.backend.admin.application;

import java.util.Optional;

public interface AdminAuthUseCases {

    Optional<String> login(String password);

    // Vacío si el token de Google no es válido; NOT_REGISTERED si es válido pero el email no es de
    // ningún admin, socio ni inversor activo.
    GoogleLoginResult loginWithGoogle(String idToken);

    Optional<Session> authenticate(String token);

    record GoogleLoginResult(Status status, String token, Session session) {
        public enum Status { OK, INVALID, NOT_REGISTERED }
    }
}
