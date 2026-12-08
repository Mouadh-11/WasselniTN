package tn.wasselni.payment.service;

import tn.wasselni.payment.model.Payment;
import tn.wasselni.payment.model.PaymentStatus;
import tn.wasselni.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Logique de paiement. Le "fournisseur de paiement" est simule : tout paiement
 * strictement positif et inferieur au plafond est accepte.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    public record Result(String status, Payment payment, String message) {
    }

    private final PaymentRepository repository;

    @Value("${payment.max-amount}")
    private BigDecimal maxAmount;

    @Transactional
    public Result process(long reservationId, long passengerId, BigDecimal amount, String currency, String method) {
        Optional<Payment> existing = repository.findByReservationId(reservationId);
        if (existing.isPresent()) {
            Payment p = existing.get();
            if (p.getStatus() == PaymentStatus.PAID) {
                return new Result("PAID", p, "Paiement déjà enregistré");   // idempotent
            }
            return new Result("FAILED", p, "Cette réservation a déjà été remboursée");
        }
        if (amount == null || amount.signum() <= 0) {
            return new Result("FAILED", null, "Montant invalide");
        }
        if (amount.compareTo(maxAmount) > 0) {
            return new Result("DECLINED", null, "Paiement refusé : montant supérieur au plafond autorisé");
        }

        Payment payment = repository.save(Payment.builder()
            .reservationId(reservationId)
            .passengerId(passengerId)
            .amount(amount)
            .currency(currency == null || currency.isBlank() ? "TND" : currency)
            .method(method == null || method.isBlank() ? "CARD" : method)
            .status(PaymentStatus.PAID)
            .build());
        payment.setInvoiceNumber(String.format("INV-%d-%06d", LocalDateTime.now().getYear(), payment.getId()));
        payment = repository.save(payment);
        log.info("Paiement enregistre : reservation={} facture={} montant={}",
            reservationId, payment.getInvoiceNumber(), amount);
        return new Result("PAID", payment, "Paiement accepté");
    }

    @Transactional
    public Result refund(long reservationId, String reason) {
        Optional<Payment> found = repository.findByReservationId(reservationId);
        if (found.isEmpty()) {
            return new Result("NOT_FOUND", null, "Aucun paiement pour cette réservation");
        }
        Payment p = found.get();
        if (p.getStatus() == PaymentStatus.REFUNDED) {
            return new Result("ALREADY_REFUNDED", p, "Déjà remboursé");
        }
        p.setStatus(PaymentStatus.REFUNDED);
        p.setRefundedAt(LocalDateTime.now());
        p.setRefundReason(reason);
        repository.save(p);
        log.info("Remboursement effectue : reservation={} facture={}", reservationId, p.getInvoiceNumber());
        return new Result("REFUNDED", p, "Remboursement effectué");
    }

    @Transactional(readOnly = true)
    public Optional<Payment> findInvoice(long reservationId) {
        return repository.findByReservationId(reservationId);
    }
}
