package com.fiflip.backend.finance.application;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Montos y fechas como se muestran en el admin: "US$2.100", "$1.260.000", "18/12/2026". */
final class Money {

    private Money() {
    }

    static String format(double amount, String currency) {
        DecimalFormat format = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("es-AR")));
        return ("ARS".equals(currency) ? "$" : "US$") + format.format(Math.round(amount));
    }

    // "2026-12-18" → "18/12/2026"; si no tiene esa forma, tal cual.
    static String date(String iso) {
        String[] parts = iso.split("-");
        return parts.length == 3 ? parts[2] + "/" + parts[1] + "/" + parts[0] : iso;
    }
}
