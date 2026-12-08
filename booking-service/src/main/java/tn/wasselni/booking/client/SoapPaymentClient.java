package tn.wasselni.booking.client;

import tn.wasselni.booking.exception.ServiceUnavailableException;
import tn.wasselni.booking.soap.GetInvoiceRequest;
import tn.wasselni.booking.soap.GetInvoiceResponse;
import tn.wasselni.booking.soap.ProcessPaymentRequest;
import tn.wasselni.booking.soap.ProcessPaymentResponse;
import tn.wasselni.booking.soap.RefundPaymentRequest;
import tn.wasselni.booking.soap.RefundPaymentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.oxm.XmlMappingException;
import org.springframework.stereotype.Component;
import org.springframework.ws.WebServiceException;
import org.springframework.ws.WebServiceMessage;
import org.springframework.ws.client.core.WebServiceTemplate;
import org.springframework.ws.soap.SoapMessage;
import org.springframework.xml.transform.StringSource;

import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import java.math.BigDecimal;

/**
 * Client SOAP du Payment Service. Chaque requete porte un en-tete WS-Security
 * (UsernameToken) verifie cote Payment par UsernameTokenInterceptor.
 */
@Slf4j
@Component
public class SoapPaymentClient implements PaymentClient {

    private static final String WSSE_NS =
        "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd";
    private static final String PASSWORD_TEXT =
        "http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-username-token-profile-1.0#PasswordText";

    private final WebServiceTemplate template;
    private final String username;
    private final String password;

    public SoapPaymentClient(WebServiceTemplate paymentWebServiceTemplate,
                             @Value("${payment.soap.username}") String username,
                             @Value("${payment.soap.password}") String password) {
        this.template = paymentWebServiceTemplate;
        this.username = username;
        this.password = password;
    }

    @Override
    public PaymentResult charge(long reservationId, long passengerId, BigDecimal amount) {
        ProcessPaymentRequest request = new ProcessPaymentRequest();
        request.setReservationId(reservationId);
        request.setPassengerId(passengerId);
        request.setAmount(amount);
        request.setCurrency("TND");
        request.setMethod("CARD");
        ProcessPaymentResponse r = (ProcessPaymentResponse) call(request);
        return new PaymentResult(r.getStatus(), r.getInvoiceNumber(), r.getMessage());
    }

    @Override
    public PaymentResult refund(long reservationId, String reason) {
        RefundPaymentRequest request = new RefundPaymentRequest();
        request.setReservationId(reservationId);
        request.setReason(reason);
        RefundPaymentResponse r = (RefundPaymentResponse) call(request);
        return new PaymentResult(r.getStatus(), null, r.getMessage());
    }

    @Override
    public InvoiceView getInvoice(long reservationId) {
        GetInvoiceRequest request = new GetInvoiceRequest();
        request.setReservationId(reservationId);
        GetInvoiceResponse r = (GetInvoiceResponse) call(request);
        return new InvoiceView(r.isFound(), r.getInvoiceNumber(), r.getReservationId(), r.getPassengerId(),
            r.getAmount(), r.getCurrency(), r.getStatus(), r.getIssuedAt());
    }

    private Object call(Object request) {
        try {
            Object response = template.marshalSendAndReceive(request, this::addSecurityHeader);
            if (response == null) {
                throw new ServiceUnavailableException("Reponse vide du Payment Service");
            }
            return response;
        } catch (WebServiceException | XmlMappingException e) {
            log.error("Appel SOAP vers le Payment Service en echec", e);
            throw new ServiceUnavailableException("Payment Service indisponible");
        }
    }

    /** Ajoute l'en-tete wsse:Security / wsse:UsernameToken a la requete SOAP. */
    private void addSecurityHeader(WebServiceMessage message) throws TransformerException {
        SoapMessage soap = (SoapMessage) message;
        String xml = "<wsse:Security xmlns:wsse=\"" + WSSE_NS + "\">"
            + "<wsse:UsernameToken>"
            + "<wsse:Username>" + escape(username) + "</wsse:Username>"
            + "<wsse:Password Type=\"" + PASSWORD_TEXT + "\">" + escape(password) + "</wsse:Password>"
            + "</wsse:UsernameToken>"
            + "</wsse:Security>";
        TransformerFactory.newInstance().newTransformer()
            .transform(new StringSource(xml), soap.getSoapHeader().getResult());
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
