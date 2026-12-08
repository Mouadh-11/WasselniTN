package tn.wasselni.booking.controller;

import tn.wasselni.booking.dto.request.ReservationRequest;
import tn.wasselni.booking.dto.response.InvoiceResponse;
import tn.wasselni.booking.dto.response.ReservationResponse;
import tn.wasselni.booking.dto.response.WaitingListResponse;
import tn.wasselni.booking.security.AuthUser;
import tn.wasselni.booking.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    /** POST /api/reservations : reserve une place sur un trajet */
    @PostMapping
    public ResponseEntity<ReservationResponse> reserve(AuthUser user, @Valid @RequestBody ReservationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.reserve(user, request));
    }

    /** PATCH /api/reservations/{id}/confirm : le conducteur confirme */
    @PatchMapping("/{id}/confirm")
    public ResponseEntity<ReservationResponse> confirm(@PathVariable Long id, AuthUser user) {
        return ResponseEntity.ok(reservationService.confirm(id, user));
    }

    /** DELETE /api/reservations/{id} : le passager annule (delai de 24h) */
    @DeleteMapping("/{id}")
    public ResponseEntity<ReservationResponse> cancel(@PathVariable Long id, AuthUser user) {
        return ResponseEntity.ok(reservationService.cancel(id, user));
    }

    /** GET /api/reservations/me : mes reservations (passager) */
    @GetMapping("/me")
    public ResponseEntity<List<ReservationResponse>> myReservations(AuthUser user) {
        return ResponseEntity.ok(reservationService.getMyReservations(user));
    }

    /** GET /api/reservations/driver : reservations recues sur mes trajets (conducteur) */
    @GetMapping("/driver")
    public ResponseEntity<List<ReservationResponse>> driverReservations(AuthUser user) {
        return ResponseEntity.ok(reservationService.getReservationsOnMyTrips(user));
    }

    /** GET /api/reservations/driver/pending-count : badge de la barre de navigation */
    @GetMapping("/driver/pending-count")
    public ResponseEntity<Long> driverPendingCount(AuthUser user) {
        return ResponseEntity.ok(reservationService.getPendingCount(user));
    }

    /** GET /api/reservations/trip/{tripId} : reservations confirmees d'un trajet (conducteur) */
    @GetMapping("/trip/{tripId}")
    public ResponseEntity<List<ReservationResponse>> reservationsForTrip(@PathVariable Long tripId, AuthUser user) {
        return ResponseEntity.ok(reservationService.getReservationsForTrip(tripId, user));
    }

    /** GET /api/reservations/{id}/invoice : facture (via SOAP getInvoice) */
    @GetMapping("/{id}/invoice")
    public ResponseEntity<InvoiceResponse> invoice(@PathVariable Long id, AuthUser user) {
        return ResponseEntity.ok(reservationService.getInvoice(id, user));
    }

    // ─── Liste d'attente ───

    @PostMapping("/waiting/{tripId}")
    public ResponseEntity<WaitingListResponse> joinWaiting(@PathVariable Long tripId, AuthUser user) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationService.joinWaitingList(user, tripId));
    }

    @DeleteMapping("/waiting/{tripId}")
    public ResponseEntity<Void> leaveWaiting(@PathVariable Long tripId, AuthUser user) {
        reservationService.leaveWaitingList(user, tripId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/waiting/me")
    public ResponseEntity<List<WaitingListResponse>> myWaitingList(AuthUser user) {
        return ResponseEntity.ok(reservationService.getMyWaitingList(user));
    }
}
