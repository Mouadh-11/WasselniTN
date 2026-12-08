package tn.wasselni.gateway.filter;

import tn.wasselni.gateway.security.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Authentification centralisee (role de la Gateway dans la fiche) :
 *  1. supprime les en-tetes X-User-* envoyes par le client (anti-usurpation) ;
 *  2. verifie le JWT ;
 *  3. ajoute X-User-Id / X-User-Email / X-User-Name / X-User-Role pour les services en aval ;
 *  4. renvoie 401 si la route est protegee et le token absent ou invalide.
 */
@Component
public class JwtAuthGlobalFilter implements GlobalFilter, Ordered {

    private static final List<String> USER_HEADERS =
        List.of("X-User-Id", "X-User-Email", "X-User-Name", "X-User-Role");

    private final JwtService jwtService;

    public JwtAuthGlobalFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        ServerHttpRequest.Builder builder = request.mutate()
            .headers(h -> USER_HEADERS.forEach(h::remove));

        Optional<Claims> claims = extractClaims(request);
        if (claims.isPresent()) {
            Claims c = claims.get();
            long userId = ((Number) c.get("uid")).longValue();
            String email = c.getSubject();
            String name = String.valueOf(c.get("name"));
            String role = String.valueOf(c.get("role"));
            builder.headers(h -> {
                h.set("X-User-Id", String.valueOf(userId));
                h.set("X-User-Email", email);
                h.set("X-User-Name", URLEncoder.encode(name, StandardCharsets.UTF_8));
                h.set("X-User-Role", role);
            });
        } else if (!isPublic(request)) {
            return unauthorized(exchange);
        }

        return chain.filter(exchange.mutate().request(builder.build()).build());
    }

    private Optional<Claims> extractClaims(ServerHttpRequest request) {
        String auth = request.getHeaders().getFirst("Authorization");
        if (auth == null || !auth.startsWith("Bearer ")) {
            return Optional.empty();
        }
        try {
            Claims claims = jwtService.parse(auth.substring(7));
            return claims.get("uid") == null ? Optional.empty() : Optional.of(claims);
        } catch (JwtException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

    /** Routes accessibles sans token (comme dans l'ancien SecurityConfig). */
    private boolean isPublic(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        if (HttpMethod.OPTIONS.equals(method)) return true;
        if (path.equals("/api/auth/login") || path.equals("/api/auth/register")) return true;
        if (HttpMethod.GET.equals(method)) {
            // la position d'un conducteur n'est jamais publique
            if (path.endsWith("/tracking")) return false;
            if (path.startsWith("/api/trips") || path.startsWith("/uploads/")) return true;
            if (path.matches("/api/users/\\d+")) return true;
        }
        return false;
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        var response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] body = "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Token manquant ou invalide\"}"
            .getBytes(StandardCharsets.UTF_8);
        return response.writeWith(Mono.just(response.bufferFactory().wrap(body)));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
