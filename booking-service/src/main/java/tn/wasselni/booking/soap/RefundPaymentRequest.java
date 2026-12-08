package tn.wasselni.booking.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

/** Message SOAP "refundPaymentRequest" (voir payments.xsd). */
@Data
@XmlRootElement(name = "refundPaymentRequest")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"reservationId", "reason"})
public class RefundPaymentRequest {
    private long reservationId;
    private String reason;
}
