package com.fiflip.backend.admin.application;

/**
 * Quién hizo el pedido al admin. El admin (la contraseña de siempre, o una cuenta de Google listada en
 * ADMIN_EMAILS) puede todo; un socio o un inversor entra con su cuenta de Google y solo usa la
 * pestaña "Gestión", con los permisos que decide el módulo finance según {@code partnerId}.
 */
public record Session(Role role, Long partnerId) {

    public enum Role { ADMIN, SOCIO, INVERSOR }

    public static Session admin() {
        return new Session(Role.ADMIN, null);
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
