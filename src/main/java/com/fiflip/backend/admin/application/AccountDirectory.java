package com.fiflip.backend.admin.application;

import java.util.Optional;

/**
 * Busca qué socio o inversor activo tiene ese email de Google (lo implementa el módulo finance, que es
 * donde se cargan los socios).
 */
public interface AccountDirectory {

    Optional<Session> findByEmail(String email);
}
