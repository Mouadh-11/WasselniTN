package tn.wasselni.booking.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;
import java.math.BigDecimal;

/** Message SOAP "getInvoiceResponse" (voir payments.xsd). */
@Data
@XmlRootElement(name = "getInvoiceResponse")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"found", "invoiceNumber", "reservationId", "passengerId", "amount", "currency", "status", "issuedAt"})
public class GetInvoiceResponse {
    private boolean found;
    private String invoiceNumber;
    private Long reservationId;
    private Long passengerId;
    private BigDecimal amount;
    private String currency;
    private String status;
    private String issuedAt;
}
