-- =============================================================
-- V1 : comptes des utilisateurs (personnel du salon uniquement :
-- les clients n'ont pas besoin de compte pour prendre un ticket)
-- =============================================================
CREATE TABLE utilisateur (
    id            BIGINT       AUTO_INCREMENT PRIMARY KEY,
    nom           VARCHAR(100) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    -- mot de passe haché avec BCrypt (jamais stocké en clair)
    mot_de_passe  VARCHAR(100) NOT NULL,
    -- ADMIN ou BARBIER
    role          VARCHAR(20)  NOT NULL,
    -- pour un compte BARBIER : son salon et sa fiche dans salon-service (références par id)
    salon_id      BIGINT       NULL,
    barbier_id    BIGINT       NULL,
    actif         BOOLEAN      NOT NULL DEFAULT TRUE,
    date_creation DATETIME     NOT NULL,
    CONSTRAINT uk_utilisateur_email UNIQUE (email)
);
