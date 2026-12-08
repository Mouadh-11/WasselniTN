package tn.wasselni.booking.config;

import tn.wasselni.booking.soap.GetInvoiceRequest;
import tn.wasselni.booking.soap.GetInvoiceResponse;
import tn.wasselni.booking.soap.ProcessPaymentRequest;
import tn.wasselni.booking.soap.ProcessPaymentResponse;
import tn.wasselni.booking.soap.RefundPaymentRequest;
import tn.wasselni.booking.soap.RefundPaymentResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.ws.client.core.WebServiceTemplate;

@Configuration
public class SoapClientConfig {

    @Bean
    public Jaxb2Marshaller paymentMarshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setClassesToBeBound(
            ProcessPaymentRequest.class, ProcessPaymentResponse.class,
            RefundPaymentRequest.class, RefundPaymentResponse.class,
            GetInvoiceRequest.class, GetInvoiceResponse.class);
        return marshaller;
    }

    @Bean
    public WebServiceTemplate paymentWebServiceTemplate(Jaxb2Marshaller paymentMarshaller,
                                                        @Value("${payment.soap.url}") String url) {
        WebServiceTemplate template = new WebServiceTemplate();
        template.setMarshaller(paymentMarshaller);
        template.setUnmarshaller(paymentMarshaller);
        template.setDefaultUri(url);
        return template;
    }
}
