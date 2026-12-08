package tn.wasselni.booking.service;

import tn.wasselni.booking.client.NotificationPort;
import tn.wasselni.booking.client.PaymentClient;
import tn.wasselni.booking.dto.response.InvoiceResponse;
import tn.wasselni.booking.client.TripClient;
import tn.wasselni.booking.client.TripView;
import tn.wasselni.booking.dto.request.ReservationRequest;
import tn.wasselni.booking.dto.response.ReservationResponse;
import tn.wasselni.booking.dto.response.WaitingListResponse;
import tn.wasselni.booking.exception.ForbiddenException;
import tn.wasselni.booking.exception.ResourceNotFoundException;
import tn.wasselni.booking.model.NotifType;
import tn.wasselni.booking.model.Reservation;
import tn.wasselni.booking.model.ReservationStatus;
import tn.wasselni.booking.model.WaitingListEntry;
import tn.wasselni.booking.repository.ReservationRepository;
import tn.wasselni.booking.repository.WaitingListRepository;
import tn.wasselni.booking.security.AuthUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private static final int CANCEL_DEADLINE_HOURS = 24;
    private static final List<ReservationStatus> ACTIVE_STATUSES =
        List.of(ReservationStatus.PENDING, ReservationStatus.CONFIRMED);

    private final ReservationRepository reservationRepo;
    private final WaitingListRepository waitingListRepo;
    private final TripClient tripClient;
    private final NotificationPort notifications;
    private final PaymentClient paymentClient;

    // ─────────────────────────────────────────────────────────────────────
    // RESERVATION
    // ─────────────────────────────────────────────────────────────────────

    /**
     * Cree une reservation PENDING. La place est prise atomiquement dans le Trip Service
     * (REST), puis la reservation est enregistree dans la base de Booking.
     */
    @Transactional
    public ReservationResponse reserve(AuthUser passenger, ReservationRequest req) {
        TripView trip = tripClient.getTrip(req.getTripId());

        if (trip.driverId().equals(passenger.id())) {
            throw new IllegalStateException("Vous ne pouvez pas réserver votre propre trajet");
        }
        if (!"ACTIVE".equals(trip.status())) {
            throw new IllegalStateException("Ce trajet n'accepte plus de réservations (statut : " + trip.status() + ")");
        }
        if (trip.seatsAvailable() == null || trip.seatsAvailable() <= 0) {
            throw new IllegalStateException("Il n'y a plus de places disponibles");
        }
        if (reservationRepo.existsByTripIdAndPassengerIdAndStatusIn(trip.id(), passenger.id(), ACTIVE_STATUSES)) {
            throw new IllegalStateException("Vous avez déjà une réservation en cours pour ce trajet");
        }

        tripClient.reserveSeat(trip.id());

        Reservation reservation;
        try {
            reservation = reservationRepo.saveAndFlush(Reservation.builder()
                .tripId(trip.id())
                .passengerId(passenger.id())
                .passengerName(passenger.name())
                .driverId(trip.driverId())
                .driverName(trip.driverName())
                .origin(trip.origin())
                .destination(trip.destination())
                .departureDate(trip.departureDate())
                .departureTime(trip.departureTime())
                .price(trip.price())
                .status(ReservationStatus.PENDING)
                .build());
        } catch (RuntimeException ex) {
            tripClient.releaseSeatQuietly(trip.id()); // compensation : on rend la place
            throw ex;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("reservationId", reservation.getId());
        payload.put("passengerId", passenger.id());
        payload.put("passengerName", passenger.name());
        payload.put("tripId", trip.id());
        payload.put("origin", trip.origin());
        payload.put("destination", trip.destination());
        notifications.notify(trip.driverId(), NotifType.RESERVATION_CREATED, payload);

        return toResponse(reservation);
    }

    /**
     * Annule une reservation (possible uniquement si le depart est dans plus de 24h).
     * Rend la place au Trip Service et promeut le premier de la liste d'attente.
     */
    @Transactional
    public ReservationResponse cancel(Long reservationId, AuthUser passenger) {
        Reservation res = findReservation(reservationId);

        if (!res.getPassengerId().equals(passenger.id())) {
            throw new ForbiddenException("Vous ne pouvez pas annuler cette réservation");
        }
        if (res.getStatus() == ReservationStatus.CANCELLED) {
            throw new IllegalStateException("Cette réservation est déjà annulée");
        }
        if (!computeCanCancel(res)) {
            throw new IllegalStateException(
                "L'annulation n'est plus possible à moins de " + CANCEL_DEADLINE_HOURS + "h du départ");
        }

        // Remboursement (SOAP) si la reservation avait ete payee. Fait AVANT de modifier la
        // reservation : si le Payment Service echoue, l'annulation est refusee et rien n'est perdu.
        if ("PAID".equals(res.getPaymentStatus())) {
            PaymentClient.PaymentResult refund = paymentClient.refund(res.getId(), "Annulation par le passager");
            if ("REFUNDED".equals(refund.status()) || "ALREADY_REFUNDED".equals(refund.status())) {
                res.setPaymentStatus("REFUNDED");
                Map<String, Object> refundPayload = new LinkedHashMap<>();
                refundPayload.put("tripId", res.getTripId());
                refundPayload.put("origin", res.getOrigin());
                refundPayload.put("destination", res.getDestination());
                notifications.notify(res.getPassengerId(), NotifType.PAYMENT_REFUNDED, refundPayload);
            } else {
                throw new IllegalStateException("Remboursement impossible : " + refund.message());
            }
        }

        res.setStatus(ReservationStatus.CANCELLED);
        res.setCancelledAt(LocalDateTime.now());
        reservationRepo.save(res);

        tripClient.releaseSeatQuietly(res.getTripId());

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("passengerId", passenger.id());
        payload.put("passengerName", passenger.name());
        payload.put("tripId", res.getTripId());
        notifications.notify(res.getDriverId(), NotifType.RESERVATION_CANCELLED, payload);

        promoteFromWaitingList(res);
        return toResponse(res);
    }

    /** Le conducteur confirme une reservation PENDING. */
    @Transactional
    public ReservationResponse confirm(Long reservationId, AuthUser driver) {
        Reservation res = findReservation(reservationId);

        if (!res.getDriverId().equals(driver.id())) {
            throw new ForbiddenException("Seul le conducteur peut confirmer cette réservation");
        }
        if (res.getStatus() != ReservationStatus.PENDING) {
            throw new IllegalStateException("Cette réservation n'est pas en attente (statut : " + res.getStatus() + ")");
        }

        // Paiement (SOAP) au moment ou le conducteur confirme. Si le paiement est refuse ou si le
        // Payment Service est indisponible, la reservation reste PENDING.
        PaymentClient.PaymentResult payment = null;
        BigDecimal price = res.getPrice();
        if (price != null && price.signum() > 0) {
            payment = paymentClient.charge(res.getId(), res.getPassengerId(), price);
            if (!"PAID".equals(payment.status())) {
                throw new IllegalStateException("Paiement refusé : " + payment.message());
            }
            res.setPaymentStatus("PAID");
            res.setInvoiceNumber(payment.invoiceNumber());
        } else {
            res.setPaymentStatus("FREE");
        }

        res.setStatus(ReservationStatus.CONFIRMED);
        try {
            reservationRepo.saveAndFlush(res);
        } catch (RuntimeException ex) {
            if (payment != null) {
                try {
                    paymentClient.refund(res.getId(), "Echec de confirmation");   // compensation
                } catch (RuntimeException ignored) {
                    // le remboursement sera a rejouer manuellement
                }
            }
            throw ex;
        }

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("driverName", res.getDriverName());
        payload.put("tripId", res.getTripId());
        payload.put("origin", res.getOrigin());
        payload.put("destination", res.getDestination());
        notifications.notify(res.getPassengerId(), NotifType.RESERVATION_CONFIRMED, payload);

        if (payment != null) {
            Map<String, Object> paymentPayload = new LinkedHashMap<>();
            paymentPayload.put("amount", price);
            paymentPayload.put("currency", "TND");
            paymentPayload.put("invoiceNumber", payment.invoiceNumber());
            notifications.notify(res.getPassengerId(), NotifType.PAYMENT_RECEIVED, paymentPayload);
        }

        return toResponse(res);
    }

    // ─────────────────────────────────────────────────────────────────────
    // LISTE D'ATTENTE
    // ─────────────────────────────────────────────────────────────────────

    @Transactional
    public WaitingListResponse joinWaitingList(AuthUser user, Long tripId) {
        TripView trip = tripClient.getTrip(tripId);

        if ("CANCELLED".equals(trip.status()) || "COMPLETED".equals(trip.status())) {
            throw new IllegalStateException("Ce trajet n'est plus disponible");
        }
        if (trip.driverId().equals(user.id())) {
            throw new IllegalStateException("Vous ne pouvez pas rejoindre la liste d'attente de votre propre trajet");
        }
        if (reservationRepo.existsByTripIdAndPassengerIdAndStatusIn(tripId, user.id(), ACTIVE_STATUSES)) {
            throw new IllegalStateException("Vous avez déjà une réservation pour ce trajet");
        }
        if (waitingListRepo.existsByTripIdAndUserId(tripId, user.id())) {
            throw new IllegalStateException("Vous êtes déjà en liste d'attente pour ce trajet");
        }

        int nextPosition = waitingListRepo.findMaxPositionByTripId(tripId) + 1;
        WaitingListEntry entry = waitingListRepo.save(WaitingListEntry.builder()
            .tripId(tripId)
            .userId(user.id())
            .position(nextPosition)
            .driverName(trip.driverName())
            .origin(trip.origin())
            .destination(trip.destination())
            .departureDate(trip.departureDate())
            .departureTime(trip.departureTime())
            .build());
        return toWlResponse(entry);
    }

    @Transactional
    public void leaveWaitingList(AuthUser user, Long tripId) {
        WaitingListEntry entry = waitingListRepo.findByTripIdAndUserId(tripId, user.id())
            .orElseThrow(() -> new ResourceNotFoundException("Vous n'êtes pas en liste d'attente pour ce trajet"));
        waitingListRepo.delete(entry);
    }

    // ─────────────────────────────────────────────────────────────────────
    // CONSULTATION
    // ─────────────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<ReservationResponse> getMyReservations(AuthUser user) {
        return reservationRepo.findByPassengerIdOrderByCreatedAtDesc(user.id())
            .stream().map(this::toResponse).toList();
    }

    /** Reservations recues sur les trajets du conducteur connecte */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsOnMyTrips(AuthUser user) {
        return reservationRepo.findByDriverIdOrderByCreatedAtDesc(user.id())
            .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<WaitingListResponse> getMyWaitingList(AuthUser user) {
        return waitingListRepo.findByUserIdOrderByJoinedAtDesc(user.id())
            .stream().map(this::toWlResponse).toList();
    }

    @Transactional(readOnly = true)
    public long getPendingCount(AuthUser user) {
        return reservationRepo.countByDriverIdAndStatus(user.id(), ReservationStatus.PENDING);
    }

    /** Reservations confirmees d'un trajet (visible par le conducteur uniquement) */
    @Transactional(readOnly = true)
    public List<ReservationResponse> getReservationsForTrip(Long tripId, AuthUser user) {
        TripView trip = tripClient.getTrip(tripId);
        if (!trip.driverId().equals(user.id())) {
            throw new ForbiddenException("Accès réservé au conducteur de ce trajet");
        }
        return reservationRepo.findByTripIdAndStatus(tripId, ReservationStatus.CONFIRMED)
            .stream().map(this::toResponse).toList();
    }

    // ─────────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────────

    /** Identifiants des passagers confirmes d'un trajet (utilise par le Trip Service pour le suivi). */
    @Transactional(readOnly = true)
    public List<Long> getConfirmedPassengerIds(Long tripId) {
        return reservationRepo.findByTripIdAndStatus(tripId, ReservationStatus.CONFIRMED)
            .stream().map(Reservation::getPassengerId).distinct().toList();
    }

    /** Facture d'une reservation, lue aupres du Payment Service (SOAP getInvoice). */
    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(Long reservationId, AuthUser user) {
        Reservation res = findReservation(reservationId);
        if (!res.getPassengerId().equals(user.id()) && !res.getDriverId().equals(user.id())) {
            throw new ForbiddenException("Vous n'avez pas accès à cette facture");
        }
        PaymentClient.InvoiceView view = paymentClient.getInvoice(reservationId);
        if (!view.found()) {
            throw new ResourceNotFoundException("Aucune facture pour cette réservation");
        }
        InvoiceResponse dto = new InvoiceResponse();
        dto.setInvoiceNumber(view.invoiceNumber());
        dto.setReservationId(view.reservationId());
        dto.setPassengerId(view.passengerId());
        dto.setAmount(view.amount());
        dto.setCurrency(view.currency());
        dto.setStatus(view.status());
        dto.setIssuedAt(view.issuedAt());
        return dto;
    }

    /** Notifie le premier de la liste d'attente (il doit ensuite reserver la place liberee). */
    private void promoteFromWaitingList(Reservation cancelled) {
        List<WaitingListEntry> queue = waitingListRepo.findByTripIdOrderByPosition(cancelled.getTripId());
        if (queue.isEmpty()) {
            return;
        }
        WaitingListEntry first = queue.get(0);

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("tripId", cancelled.getTripId());
        payload.put("origin", cancelled.getOrigin());
        payload.put("destination", cancelled.getDestination());
        notifications.notify(first.getUserId(), NotifType.WAITING_LIST_PROMOTED, payload);

        waitingListRepo.delete(first);
        int pos = 1;
        for (WaitingListEntry entry : queue.subList(1, queue.size())) {
            entry.setPosition(pos++);
            waitingListRepo.save(entry);
        }
    }

    private Reservation findReservation(Long id) {
        return reservationRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Réservation " + id + " introuvable"));
    }

    private boolean computeCanCancel(Reservation r) {
        if (r.getStatus() == ReservationStatus.CANCELLED) return false;
        if (r.getDepartureDate() == null) return true;
        LocalDateTime departure = r.getDepartureTime() != null
            ? r.getDepartureDate().atTime(r.getDepartureTime())
            : r.getDepartureDate().atStartOfDay();
        return LocalDateTime.now().plusHours(CANCEL_DEADLINE_HOURS).isBefore(departure);
    }

    private ReservationResponse toResponse(Reservation r) {
        ReservationResponse dto = new ReservationResponse();
        dto.setId(r.getId());
        dto.setStatus(r.getStatus());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setCancelledAt(r.getCancelledAt());
        dto.setTripId(r.getTripId());
        dto.setOrigin(r.getOrigin());
        dto.setDestination(r.getDestination());
        dto.setDepartureDate(r.getDepartureDate());
        dto.setDepartureTime(r.getDepartureTime());
        dto.setPrice(r.getPrice());
        dto.setDriverId(r.getDriverId());
        dto.setDriverName(r.getDriverName());
        dto.setPassengerId(r.getPassengerId());
        dto.setPassengerName(r.getPassengerName());
        dto.setCanCancel(computeCanCancel(r));
        dto.setPaymentStatus(r.getPaymentStatus());
        dto.setInvoiceNumber(r.getInvoiceNumber());
        return dto;
    }

    private WaitingListResponse toWlResponse(WaitingListEntry e) {
        WaitingListResponse dto = new WaitingListResponse();
        dto.setId(e.getId());
        dto.setPosition(e.getPosition());
        dto.setJoinedAt(e.getJoinedAt());
        dto.setTripId(e.getTripId());
        dto.setOrigin(e.getOrigin());
        dto.setDestination(e.getDestination());
        dto.setDepartureDate(e.getDepartureDate());
        dto.setDepartureTime(e.getDepartureTime());
        dto.setDriverName(e.getDriverName());
        return dto;
    }
}
