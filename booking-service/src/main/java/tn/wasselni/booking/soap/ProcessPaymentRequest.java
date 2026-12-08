package tn.wasselni.booking.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;
import java.math.BigDecimal;

/** Message SOAP "processPaymentRequest" (voir payments.xsd). */
@Data
@XmlRootElement(name = "processPaymentRequest")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"reservationId", "passengerId", "amount", "currency", "method"})
public class ProcessPaymentRequest {
    private long reservationId;
    private long passengerId;
    private BigDecimal amount;
    private String currency;
    private String method;
}
