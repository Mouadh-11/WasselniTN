package tn.wasselni.booking.model;

public enum NotifType {
    RESERVATION_CREATED,     // nouvelle reservation sur ton trajet (pour le conducteur)
    RESERVATION_CONFIRMED,   // ta reservation a ete confirmee (pour le passager)
    RESERVATION_CANCELLED,   // un passager a annule sa reservation
    WAITING_LIST_PROMOTED,   // une place s'est liberee, tu es promu depuis la liste d'attente
    PAYMENT_RECEIVED,        // paiement enregistre (facture)
    PAYMENT_REFUNDED         // remboursement effectue
}
