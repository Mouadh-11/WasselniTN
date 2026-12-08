package tn.wasselni.booking.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

/** Message SOAP "processPaymentResponse" (voir payments.xsd). */
@Data
@XmlRootElement(name = "processPaymentResponse")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"status", "paymentId", "invoiceNumber", "message"})
public class ProcessPaymentResponse {
    private String status;
    private long paymentId;
    private String invoiceNumber;
    private String message;
}
