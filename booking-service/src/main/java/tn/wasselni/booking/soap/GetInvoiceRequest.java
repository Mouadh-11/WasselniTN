package tn.wasselni.booking.soap;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import lombok.Data;

/** Message SOAP "getInvoiceRequest" (voir payments.xsd). */
@Data
@XmlRootElement(name = "getInvoiceRequest")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {"reservationId"})
public class GetInvoiceRequest {
    private long reservationId;
}
