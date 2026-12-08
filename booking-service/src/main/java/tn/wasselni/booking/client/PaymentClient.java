package tn.wasselni.booking.client;

import java.math.BigDecimal;

/** Flux Booking -> Payment (SOAP) : paiement, remboursement, facture. */
public interface PaymentClient {

    record PaymentResult(String status, String invoiceNumber, String message) {
    }

    record InvoiceView(boolean found, String invoiceNumber, Long reservationId, Long passengerId,
                       BigDecimal amount, String currency, String status, String issuedAt) {
    }

    PaymentResult charge(long reservationId, long passengerId, BigDecimal amount);

    PaymentResult refund(long reservationId, String reason);

    InvoiceView getInvoice(long reservationId);
}
