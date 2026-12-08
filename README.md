# WasselniTN

Plateforme de covoiturage interurbain en architecture **microservices**
(projet de Tarhouni Mouadh et Anis Ben Imhammad).

## Architecture

```
Navigateur ──► Frontend (nginx :3000) ──► API Gateway :8080  (JWT, routage)
                                               │ REST
                    ┌──────────────────────────┼───────────────┐
                    ▼                          ▼               ▼
              User Service              Trip Service ◄──REST── Booking Service
              REST · PostgreSQL         REST · PostgreSQL      REST · PostgreSQL
                                             │ gRPC             │ SOAP        │ gRPC
                                             ▼                  ▼             │
                                      Tracking Service   Payment Service      │
                                      gRPC · Redis       SOAP · PostgreSQL    │
                                             │ gRPC                           │
                                             ▼                                ▼
                                          Notification Service (gRPC · MongoDB)
```

| Service | Port | Protocole | Base | Rôle |
|---|---|---|---|---|
| `api-gateway` | 8090 (public, 8080 dans Docker) | REST | – | Point d'entrée, vérifie le JWT, ajoute `X-User-*` |
| `user-service` | 8081 | REST | PostgreSQL | Inscription, connexion, profils, véhicule |
| `trip-service` | 8082 | REST (+ gRPC client) | PostgreSQL | Trajets, recherche, démarrage/fin du suivi |
| `booking-service` | 8083 | REST (+ SOAP, gRPC clients) | PostgreSQL | Réservations, liste d'attente |
| `payment-service` | 8084 | **SOAP** | PostgreSQL | Paiement, remboursement, factures |
| `tracking-service` | 9091 | **gRPC** | Redis | Position GPS, heure d'arrivée estimée, retards |
| `notification-service` | 9090 | **gRPC** | MongoDB | Confirmations, rappels, alertes (email / SMS / push) |
| `frontend` | 3000 | HTTP | – | Interface React |

### Flux de la fiche

| Flux | Protocole | Implémentation |
|---|---|---|
| Client → Gateway → User / Trip / Booking | REST | `api-gateway` |
| Booking → Trip : vérifier / prendre une place | REST | `booking-service/client/TripClient` |
| Booking → Payment : paiement, remboursement, facture | SOAP | `booking-service/client/SoapPaymentClient` |
| Booking → Notification : confirmations | gRPC | `booking-service/client/GrpcNotificationAdapter` |
| Trip → Tracking : suivi et positions GPS | gRPC | `trip-service/client/TrackingGrpcClient` |
| Tracking → Notification : alertes de retard | gRPC | `tracking-service/client/NotificationGrpcClient` |

Ajout par rapport à la fiche : Trip appelle Booking en REST **interne** pour connaître les passagers confirmés
(afin que Tracking sache qui prévenir en cas de retard).

Principe : une base par service, aucun partage de base. Seuls le frontend et la Gateway sont exposés ;
les endpoints `/internal/**` ne sont pas routés par la Gateway.

## Lancer

Prérequis : **Docker Desktop** (prévoir ~4 Go de RAM libres).

```bash
docker compose up --build
```

Le premier build est long (7 services Java : 10 à 20 minutes). Ensuite :

- Application : http://localhost:3000
- API (Gateway) : http://localhost:8090

Quand les services sont prêts, les logs affichent `Started ...Application` (et `Serveur gRPC demarre` pour Notification et Tracking).
Pour tout arrêter et effacer les données : `docker compose down -v`.

Secrets de développement : `APP_JWT_SECRET` (Gateway + User Service) et `PAYMENT_WS_PASSWORD` (Booking + Payment)
ont des valeurs par défaut ; à redéfinir (variables d'environnement ou fichier `.env`) hors du cadre d'un test.

## Scénario de test (curl)

```bash
# 1. Un conducteur (id 1) et un passager (id 2) : copier le accessToken de chaque réponse
curl -X POST http://localhost:8090/api/auth/register -H "Content-Type: application/json" \
  -d '{"firstName":"Mouadh","lastName":"Tarhouni","email":"conducteur@test.com","password":"12345678"}'
curl -X POST http://localhost:8090/api/auth/register -H "Content-Type: application/json" \
  -d '{"firstName":"Anis","lastName":"Ben Imhammad","email":"passager@test.com","password":"12345678"}'

# 2. Le conducteur publie un trajet (date FUTURE)
curl -X POST http://localhost:8090/api/trips -H "Content-Type: application/json" \
  -H "Authorization: Bearer TOKEN_CONDUCTEUR" \
  -d '{"origin":"Sousse","destination":"Tunis","departureDate":"2027-01-15","departureTime":"08:00","seatsAvailable":3,"price":15.5}'

# 3. Le passager réserve (REST -> Trip) puis le conducteur confirme (SOAP -> Payment, gRPC -> Notification)
curl -X POST http://localhost:8090/api/reservations -H "Content-Type: application/json" \
  -H "Authorization: Bearer TOKEN_PASSAGER" -d '{"tripId":1}'
curl -X PATCH http://localhost:8090/api/reservations/1/confirm -H "Authorization: Bearer TOKEN_CONDUCTEUR"

# 4. Facture (SOAP getInvoice)
curl http://localhost:8090/api/reservations/1/invoice -H "Authorization: Bearer TOKEN_PASSAGER"

# 5. Suivi : le conducteur démarre, puis envoie une position LOIN de Tunis (ici près de Sfax, 40 km/h)
curl -X POST http://localhost:8090/api/trips/1/start -H "Authorization: Bearer TOKEN_CONDUCTEUR"
curl -X POST http://localhost:8090/api/trips/1/position -H "Content-Type: application/json" \
  -H "Authorization: Bearer TOKEN_CONDUCTEUR" -d '{"lat":34.74,"lng":10.76,"speedKmh":40}'
curl http://localhost:8090/api/trips/1/tracking -H "Authorization: Bearer TOKEN_PASSAGER"   # ETA + retard

# 6. Notifications envoyées (email / SMS / push simulés dans les logs, stockées dans MongoDB)
docker compose logs notification-service | grep -E "EMAIL|SMS|PUSH"

# 7. Fin du trajet
curl -X POST http://localhost:8090/api/trips/1/finish -H "Authorization: Bearer TOKEN_CONDUCTEUR"

# 8. Annulation / remboursement : refaire un trajet avec une date lointaine, réserver, confirmer, puis
curl -X DELETE http://localhost:8090/api/reservations/2 -H "Authorization: Bearer TOKEN_PASSAGER"   # SOAP refundPayment

# 9. Sans token : 401 renvoyé par la Gateway
curl -i http://localhost:8090/api/reservations/me
```

### Tester le service SOAP directement

Le Payment Service n'est pas exposé. Pour le tester depuis votre PC, ajoutez temporairement
`ports: ["8084:8084"]` au service `payment-service`, puis :

- WSDL (public) : http://localhost:8084/ws/payments.wsdl
- Une requête sans en-tête WS-Security est rejetée par une SOAP Fault ; avec l'en-tête `wsse:UsernameToken`
  (identifiants `PAYMENT_WS_USERNAME` / `PAYMENT_WS_PASSWORD`) elle est acceptée.

## Règles métier

- Réservation : crée une réservation `PENDING` et prend une place (verrou côté Trip) ; le conducteur confirme.
- **Paiement à la confirmation** (SOAP). S'il est refusé ou si Payment est indisponible, la réservation reste `PENDING`.
- Annulation par le passager possible jusqu'à 24 h avant le départ ; remboursement SOAP automatique si payé.
- Trajet complet : liste d'attente ; une place libérée notifie le premier de la file.
- Suivi : retard ≥ 15 min (configurable) → notification `TRIP_DELAY_ALERT` aux passagers confirmés, puis à chaque palier de 15 min.

## Ce qui change par rapport au monolithe de l'an dernier

- `Post` devient `Trip` (offres uniquement) ; `postId` devient `tripId`.
- Plus de clés étrangères entre services : ids + copie des informations utiles (nom du conducteur, trajet).
- Authentification centralisée dans la Gateway ; les services lisent `X-User-Id`, `X-User-Email`, `X-User-Name`, `X-User-Role`.
- `DELETE /api/trips/{id}` passe le trajet en `CANCELLED` (les réservations sont dans un autre service).
- Messagerie, WebSocket et avis retirés (hors fiche). Les notifications sont gérées par le Notification Service ;
  la cloche du frontend affiche désormais les réservations en attente (interrogation toutes les 20 s).

## Contrats

- gRPC : `proto/notification.proto`, `proto/tracking.proto` (copies identiques dans chaque service qui les utilise, sous `src/main/proto/`).
- SOAP : `payment-service/src/main/resources/payments.xsd` (le WSDL en est généré).

## Limites connues

- L'envoi réel d'email / SMS / push est simulé dans les logs ; le « fournisseur de paiement » est simulé (plafond configurable).
- WS-Security : profil UsernameToken en clair, implémenté sans WSS4J ; à utiliser derrière HTTPS en production.
- L'interface n'affiche pas encore l'historique des notifications (elles sont stockées dans MongoDB).
