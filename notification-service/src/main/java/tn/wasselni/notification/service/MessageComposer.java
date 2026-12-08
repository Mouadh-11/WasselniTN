package tn.wasselni.notification.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/** Construit le titre, le texte (francais) et les canaux d'envoi selon le type de notification. */
@Component
public class MessageComposer {

    public record Composed(String title, String message, List<String> channels) {
    }

    public Composed compose(String type, Map<String, String> d) {
        String origin = d.getOrDefault("origin", "?");
        String destination = d.getOrDefault("destination", "?");
        String route = origin + " → " + destination;

        return switch (type) {
            case "RESERVATION_CREATED" -> new Composed("Nouvelle réservation",
                d.getOrDefault("passengerName", "Un passager") + " souhaite réserver " + route + ".",
                List.of("PUSH", "EMAIL"));
            case "RESERVATION_CONFIRMED" -> new Composed("Réservation confirmée",
                "Votre réservation " + route + " a été confirmée par " + d.getOrDefault("driverName", "le conducteur") + ".",
                List.of("EMAIL", "SMS", "PUSH"));
            case "RESERVATION_CANCELLED" -> new Composed("Réservation annulée",
                d.getOrDefault("passengerName", "Un passager") + " a annulé sa réservation.",
                List.of("PUSH", "EMAIL"));
            case "WAITING_LIST_PROMOTED" -> new Composed("Une place s'est libérée",
                "Une place vient de se libérer sur " + route + ". Réservez vite !",
                List.of("PUSH", "SMS"));
            case "PAYMENT_RECEIVED" -> new Composed("Paiement reçu",
                "Paiement de " + d.getOrDefault("amount", "?") + " " + d.getOrDefault("currency", "TND")
                    + " enregistré. Facture " + d.getOrDefault("invoiceNumber", "-") + ".",
                List.of("EMAIL"));
            case "PAYMENT_REFUNDED" -> new Composed("Remboursement effectué",
                "Votre réservation " + route + " a été remboursée.",
                List.of("EMAIL", "PUSH"));
            case "TRIP_DELAY_ALERT" -> new Composed("Retard sur votre trajet",
                "Le trajet " + route + " a environ " + d.getOrDefault("delayMinutes", "?")
                    + " min de retard. Nouvelle arrivée estimée : " + d.getOrDefault("eta", "?") + ".",
                List.of("SMS", "PUSH"));
            default -> new Composed("Notification", "Vous avez une nouvelle notification.", List.of("PUSH"));
        };
    }
}
