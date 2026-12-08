package tn.wasselni.booking.model;

public enum ReservationStatus {
    PENDING,     // en attente de confirmation du conducteur
    CONFIRMED,   // confirmee par le conducteur
    CANCELLED    // annulee par le passager
}
