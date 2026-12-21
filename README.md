# BarberFlow — file d'attente virtuelle pour salons de barbier

Mini-projet Spring Boot & Microservices — 5ème GL, EPI Sousse (A.U. 2026/27).

Le client prend un ticket sur une borne (sans rendez-vous), choisit sa prestation et son barbier
(ou « premier barbier disponible »), suit sa position et son temps d'attente sur son téléphone,
et reçoit une notification quand son tour approche puis quand il est appelé.

## Architecture

| Service | Port | Rôle | Base de données |
|---|---|---|---|
| `config-service` | 8888 | Configuration centralisée (Spring Cloud Config, backend Git) | — |
| `discovery-service` | 8761 | Annuaire des services (Eureka) | — |
| `gateway-service` | 8080 | Point d'entrée unique, routage dynamique, vérification des JWT | — |
| `salon-service` | 8081 | Salons, barbiers, prestations | `barberflow_salon` |
| `file-service` | 8082 | Tickets et file d'attente | `barberflow_file` |
| `notification-service` | 8083 | Notifications des clients (consommateur RabbitMQ, email) | `barberflow_notification` |
| `auth-service` | 8084 | Comptes, inscription, connexion, génération des JWT | `barberflow_auth` |

La configuration de tous les services est dans
`config-service/src/main/resources/config-repo/`, lue **sur GitHub** par `config-service`.
Toute modification de configuration doit donc être **commitée et poussée**.

### Concepts mis en œuvre

- **Flyway** : chaque service métier crée son schéma avec des scripts versionnés (`db/migration`).
  Hibernate est en `ddl-auto: validate` (il vérifie, il ne crée rien).
- **Pattern DTO** : dans tous les services métier ; dans `file-service`, `TicketResponseDTO`
  contient la position et le temps d'attente, calculés et absents de l'entité.
- **Communication synchrone (OpenFeign)** : `file-service` → `salon-service`
  (vérification d'existence du barbier et de la prestation, compétences du barbier,
  équipe du salon pour l'écran TV, mise à jour du statut du barbier).
- **Communication asynchrone (RabbitMQ)** : `file-service` publie `TICKET_CREE`,
  `CLIENT_APPELE`, `BIENTOT_VOTRE_TOUR` dans l'exchange topic `barberflow.tickets` ;
  `notification-service` consomme la file `notification.tickets` (clé `ticket.#`),
  enregistre une notification et envoie un email.
- **Sécurité JWT** : `auth-service` (microservice de sécurité) hache les mots de passe
  en BCrypt et signe les JWT en HS256 ; la Gateway vérifie chaque JWT avec le même secret
  et autorise les routes selon le rôle (`ADMIN`, `BARBIER`).
- **Routage dynamique** : la Gateway crée une route par service inscrit dans Eureka
  (`/salon-service/**` → `salon-service`, etc.).
- **Tâche planifiée** : un client appelé qui ne se présente pas passe `ABSENT` après 5 minutes.
- **Verrouillage optimiste** (`@Version`) : deux barbiers ne peuvent pas prendre le même client.

## Prérequis

- Java 17+, Maven (ou IntelliJ IDEA)
- MySQL / MariaDB sur `localhost:3306` (XAMPP convient)
- RabbitMQ sur `localhost:5672` (identifiants `guest` / `guest`), par exemple :
  `docker run -d --name barberflow-rabbit -p 5672:5672 -p 15672:15672 rabbitmq:management`

## Variables d'environnement

Voir `.env.example`. Sous Windows (PowerShell), puis **redémarrer IntelliJ** :

```powershell
# clé JWT aléatoire (obligatoire pour auth-service et gateway-service)
$b = New-Object byte[] 48; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); setx JWT_SECRET ([Convert]::ToBase64String($b))
# seulement si MySQL a un mot de passe
setx DB_PASSWORD "..."
# facultatif : envoi réel des emails (mot de passe d'application Gmail)
setx MAIL_ACTIF "true"; setx MAIL_USERNAME "adresse@gmail.com"; setx MAIL_PASSWORD "mot-de-passe-application"
```

## Démarrage (dans cet ordre)

1. MySQL (XAMPP) et RabbitMQ
2. `config-service`
3. `discovery-service` — tableau de bord : http://localhost:8761
4. `gateway-service`
5. `salon-service`, `auth-service`, `file-service`, `notification-service`

Les bases sont créées automatiquement (`createDatabaseIfNotExist`) et remplies par Flyway.

## Comptes de démonstration

| Email | Mot de passe | Rôle |
|---|---|---|
| `admin@barberflow.tn` | `Admin@2026` | ADMIN |
| `mehdi@barberflow.tn` | `Barbier@2026` | BARBIER (salon 1, barbier 1) |
| `yassine@barberflow.tn` | `Barbier@2026` | BARBIER (salon 1, barbier 2) |

## Scénario de démonstration (toutes les requêtes passent par la Gateway : `http://localhost:8080`)

| # | Requête | Accès | Résultat attendu |
|---|---|---|---|
| 1 | `GET /salon-service/api/salons/1/prestations` | public | catalogue du salon de Sousse |
| 2 | `GET /file-service/api/tickets/salons/1/etat` | public | cartes des barbiers (Aymen en PAUSE) |
| 3 | `POST /file-service/api/tickets` `{"salonId":1,"barbierId":3,"prestationId":2,"clientPrenom":"Ali"}` | public | **409** : Karim ne fait pas de dégradé (règle vérifiée par OpenFeign) |
| 4 | `POST /file-service/api/tickets` `{"salonId":1,"barbierId":1,"prestationId":2,"clientPrenom":"Ali"}` | public | ticket #1, position, attente estimée, `codeSuivi` |
| 5 | `POST /file-service/api/tickets` `{"salonId":1,"prestationId":5,"clientPrenom":"Sami","clientEmail":"..."}` | public | ticket « premier disponible » |
| 6 | `GET /notification-service/api/notifications/suivi/{codeSuivi}` | public | notification `TICKET_CREE` (reçue via RabbitMQ) |
| 7 | `POST /file-service/api/tickets/barbiers/1/suivant` | **401** sans token | la Gateway refuse |
| 8 | `POST /auth-service/api/auth/signin` `{"email":"mehdi@barberflow.tn","motDePasse":"Barbier@2026"}` | public | `accessToken` (JWT) |
| 9 | `POST /file-service/api/tickets/barbiers/1/suivant` + `Authorization: Bearer <token>` | BARBIER | client appelé, Mehdi passe OCCUPE, notification `CLIENT_APPELE` |
| 10 | `PUT /file-service/api/tickets/{id}/demarrer` puis `/terminer` | BARBIER | Mehdi redevient DISPONIBLE |
| 11 | `POST /salon-service/api/barbiers` avec le token de Mehdi | BARBIER | **403** : réservé à l'ADMIN |

## Principales routes

**salon-service** : `GET/POST /api/salons`, `GET/PUT/DELETE /api/salons/{id}`,
`GET /api/salons/{id}/barbiers`, `GET /api/salons/{id}/prestations`,
`GET/PUT/DELETE /api/barbiers/{id}`, `POST /api/barbiers`, `PUT /api/barbiers/{id}/statut`,
`GET /api/barbiers/eligibles?salonId=&prestationId=`, `GET/POST/PUT/DELETE /api/prestations...`

**file-service** : `POST /api/tickets`, `GET|DELETE /api/tickets/suivi/{codeSuivi}`,
`GET /api/tickets/salons/{salonId}/etat`, `GET /api/tickets/salons/{salonId}?statut=`,
`POST /api/tickets/barbiers/{barbierId}/suivant`, `PUT /api/tickets/{id}/demarrer|terminer|absent`

**notification-service** : `GET /api/notifications/suivi/{codeSuivi}`,
`GET /api/notifications/salons/{salonId}`, `PUT /api/notifications/{id}/lue`

**auth-service** : `POST /api/auth/signup`, `POST /api/auth/signin`, `GET /api/auth/me`
