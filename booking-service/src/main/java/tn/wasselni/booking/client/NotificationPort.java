package tn.wasselni.booking.client;

import tn.wasselni.booking.model.NotifType;

import java.util.Map;

/**
 * Port vers le futur Notification Service (gRPC + MongoDB).
 * Pour l'instant : implementation qui ecrit dans les logs (LoggingNotificationAdapter).
 * Etape suivante : remplacer l'adaptateur par un client gRPC, sans toucher a ReservationService.
 */
public interface NotificationPort {
    void notify(Long recipientUserId, NotifType type, Map<String, Object> payload);
}
