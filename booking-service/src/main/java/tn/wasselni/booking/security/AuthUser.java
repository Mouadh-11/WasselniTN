package tn.wasselni.booking.security;

/**
 * Utilisateur authentifie, reconstruit a partir des en-tetes X-User-* poses par l'API Gateway
 * (apres validation du JWT).
 */
public record AuthUser(Long id, String email, String name, String role) {
}
