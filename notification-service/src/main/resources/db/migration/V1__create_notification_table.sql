-- =============================================================
-- V1 : table des notifications envoyées aux clients
-- ticket_id / salon_id sont des références par identifiant vers file-service
-- et salon-service (une base par microservice : pas de clé étrangère).
-- =============================================================
CREATE TABLE notification (
    id             BIGINT       AUTO_INCREMENT PRIMARY KEY,
    -- TICKET_CREE, CLIENT_APPELE, BIENTOT_VOTRE_TOUR
    type           VARCHAR(30)  NOT NULL,
    ticket_id      BIGINT       NOT NULL,
    numero_ticket  INT          NOT NULL,
    -- permet au téléphone du client de retrouver ses notifications
    code_suivi     VARCHAR(36)  NOT NULL,
    salon_id       BIGINT       NOT NULL,
    destinataire   VARCHAR(100) NOT NULL,
    email          VARCHAR(150),
    titre          VARCHAR(150) NOT NULL,
    message        VARCHAR(500) NOT NULL,
    -- EMAIL (adresse fournie) ou IN_APP (affichée seulement sur la page de suivi)
    canal          VARCHAR(10)  NOT NULL,
    -- ENVOYEE, ECHEC, NON_ENVOYEE
    statut_envoi   VARCHAR(15)  NOT NULL,
    erreur         VARCHAR(255),
    lue            BOOLEAN      NOT NULL DEFAULT FALSE,
    date_creation  DATETIME     NOT NULL,
    INDEX idx_notification_code_suivi (code_suivi),
    INDEX idx_notification_salon (salon_id)
);
