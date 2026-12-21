-- =============================================================
-- V1 : table des tickets de la file d'attente
-- Pattern « Database per service » : salon_id, barbier_id et prestation_id
-- référencent des données de salon-service (autre base) par leur identifiant,
-- donc SANS clé étrangère. La cohérence est vérifiée par appel OpenFeign.
-- =============================================================
CREATE TABLE ticket (
    id                    BIGINT       AUTO_INCREMENT PRIMARY KEY,
    -- numéro affiché au client (#1, #2...), recommence chaque jour pour chaque salon
    numero                INT          NOT NULL,
    -- identifiant public du ticket (QR code / lien de suivi sur le téléphone)
    code_suivi            VARCHAR(36)  NOT NULL,
    salon_id              BIGINT       NOT NULL,
    -- NULL tant qu'un client « premier disponible » n'a pas été appelé par un barbier
    barbier_id            BIGINT       NULL,
    premier_disponible    BOOLEAN      NOT NULL,
    prestation_id         BIGINT       NOT NULL,
    -- copie du nom, du prix et de la durée au moment du ticket (historique fiable)
    prestation_nom        VARCHAR(100) NOT NULL,
    prix                  DECIMAL(8,2) NOT NULL,
    duree_estimee_minutes INT          NOT NULL,
    client_prenom         VARCHAR(100) NOT NULL,
    client_telephone      VARCHAR(20),
    client_email          VARCHAR(150),
    -- EN_ATTENTE, APPELE, EN_COURS, TERMINE, ABSENT, ANNULE
    statut                VARCHAR(20)  NOT NULL,
    -- vrai quand le client a déjà été prévenu que son tour approche
    prevenu               BOOLEAN      NOT NULL DEFAULT FALSE,
    date_creation         DATETIME     NOT NULL,
    date_appel            DATETIME     NULL,
    date_debut            DATETIME     NULL,
    date_fin              DATETIME     NULL,
    -- verrouillage optimiste : empêche deux barbiers de prendre le même client
    version               BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_ticket_code_suivi UNIQUE (code_suivi),
    INDEX idx_ticket_salon_statut (salon_id, statut),
    INDEX idx_ticket_barbier_statut (barbier_id, statut)
);
