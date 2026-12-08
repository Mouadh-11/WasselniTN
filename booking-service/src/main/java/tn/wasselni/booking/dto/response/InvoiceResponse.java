package tn.wasselni.booking.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InvoiceResponse {
    private String invoiceNumber;
    private Long reservationId;
    private Long passengerId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String issuedAt;
}
