package com.fiflip.backend.finance.application;

public final class FinanceExceptions {

    private FinanceExceptions() {
    }

    /** La sesión no tiene permiso para eso (403). */
    public static class Forbidden extends RuntimeException {
        public Forbidden(String message) {
            super(message);
        }
    }

    /** Choca con el estado actual: otro guardó en el medio, email repetido, socio con movimientos (409). */
    public static class Conflict extends RuntimeException {
        public Conflict(String message) {
            super(message);
        }
    }

    /** El cuerpo no tiene la forma esperada (400). */
    public static class BadRequest extends RuntimeException {
        public BadRequest(String message) {
            super(message);
        }
    }

    /** No se pudo mandar un mail (502): el envío no está configurado o el proveedor lo rechazó. */
    public static class MailFailed extends RuntimeException {
        public MailFailed(String message) {
            super(message);
        }
    }
}
