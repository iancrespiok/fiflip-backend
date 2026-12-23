package com.fiflip.backend.admin.application;

import java.util.Optional;

/** Valida el ID token que devuelve "Acceder con Google" y devuelve el email verificado. */
public interface GoogleIdentityVerifier {

    Optional<String> verifiedEmail(String idToken);
}
