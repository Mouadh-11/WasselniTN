package tn.wasselni.payment.endpoint;

import tn.wasselni.payment.config.WebServiceConfig;
import tn.wasselni.payment.model.Payment;
import tn.wasselni.payment.service.PaymentService;
import tn.wasselni.payment.ws.GetInvoiceRequest;
import tn.wasselni.payment.ws.GetInvoiceResponse;
import tn.wasselni.payment.ws.ProcessPaymentRequest;
import tn.wasselni.payment.ws.ProcessPaymentResponse;
import tn.wasselni.payment.ws.RefundPaymentRequest;
import tn.wasselni.payment.ws.RefundPaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.time.format.DateTimeFormatter;
import java.util.Optional;

/** Operations SOAP du Payment Service : processPayment, refundPayment, getInvoice. */
@Endpoint
@RequiredArgsConstructor
public class PaymentEndpoint {

    private final PaymentService paymentService;

    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "processPaymentRequest")
    @ResponsePayload
    public ProcessPaymentResponse processPayment(@RequestPayload ProcessPaymentRequest request) {
        PaymentService.Result result = paymentService.process(
            request.getReservationId(), request.getPassengerId(),
            request.getAmount(), request.getCurrency(), request.getMethod());

        ProcessPaymentResponse response = new ProcessPaymentResponse();
        response.setStatus(result.status());
        response.setMessage(result.message());
        if (result.payment() != null) {
            response.setPaymentId(result.payment().getId());
            response.setInvoiceNumber(result.payment().getInvoiceNumber());
        }
        return response;
    }

    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "refundPaymentRequest")
    @ResponsePayload
    public RefundPaymentResponse refundPayment(@RequestPayload RefundPaymentRequest request) {
        PaymentService.Result result = paymentService.refund(request.getReservationId(), request.getReason());

        RefundPaymentResponse response = new RefundPaymentResponse();
        response.setStatus(result.status());
        response.setMessage(result.message());
        if (result.payment() != null) {
            response.setRefundedAmount(result.payment().getAmount());
        }
        return response;
    }

    @PayloadRoot(namespace = WebServiceConfig.NAMESPACE, localPart = "getInvoiceRequest")
    @ResponsePayload
    public GetInvoiceResponse getInvoice(@RequestPayload GetInvoiceRequest request) {
        Optional<Payment> found = paymentService.findInvoice(request.getReservationId());

        GetInvoiceResponse response = new GetInvoiceResponse();
        response.setFound(found.isPresent());
        found.ifPresent(p -> {
            response.setInvoiceNumber(p.getInvoiceNumber());
            response.setReservationId(p.getReservationId());
            response.setPassengerId(p.getPassengerId());
            response.setAmount(p.getAmount());
            response.setCurrency(p.getCurrency());
            response.setStatus(p.getStatus().name());
            response.setIssuedAt(p.getCreatedAt() == null ? null
                : p.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
        });
        return response;
    }
}
