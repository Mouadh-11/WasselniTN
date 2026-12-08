package tn.wasselni.booking.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;
import java.math.BigDecimal;

/** Message SOAP "refundPaymentResponse" (voir payments.xsd). */
@Data
@XmlRootElement(name = "refundPaymentResponse")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"status", "refundedAmount", "message"})
public class RefundPaymentResponse {
    private String status;
    private BigDecimal refundedAmount;
    private String message;
}
