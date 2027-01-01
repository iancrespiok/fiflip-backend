package com.fiflip.backend.finance.application;

/**
 * Lo que va en el mail de "recibimos tu pago". Los montos ya vienen formateados ("US$2.100", "$1.260.000").
 * collected y remaining pueden ser null (el frontend los manda si los calculó).
 */
public record PaymentNotice(String to, String clientName, String work, String amount, String date, String description,
                            String collected, String remaining) {
}
