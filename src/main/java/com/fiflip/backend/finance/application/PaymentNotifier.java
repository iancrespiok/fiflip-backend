package com.fiflip.backend.finance.application;

/** Le avisa al cliente de una refacción que recibimos su pago. Si no puede enviarlo, tira {@link FinanceExceptions.MailFailed}. */
public interface PaymentNotifier {

    void paymentReceived(PaymentNotice notice);
}
