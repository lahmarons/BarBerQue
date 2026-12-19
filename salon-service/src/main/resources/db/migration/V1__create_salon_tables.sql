-- =============================================================
-- V1 : création des tables du salon-service
-- Salon (1) ---- (N) Barbier
-- Salon (1) ---- (N) Prestation
-- Barbier (N) ---- (N) Prestation, via barbier_prestation
-- =============================================================

-- Un salon de coiffure (l'application est multi-salons)
CREATE TABLE salon (
                       id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
                       nom         VARCHAR(100) NOT NULL,
                       adresse     VARCHAR(255),
                       ville       VARCHAR(100) NOT NULL,
                       telephone   VARCHAR(20),
                       description VARCHAR(500),
                       actif       BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Un barbier travaille dans un seul salon, sur un fauteuil numéroté
CREATE TABLE barbier (
                         id              BIGINT       AUTO_INCREMENT PRIMARY KEY,
                         salon_id        BIGINT       NOT NULL,
                         nom             VARCHAR(100) NOT NULL,
                         prenom          VARCHAR(100) NOT NULL,
                         numero_fauteuil INT          NOT NULL,
                         photo_url       VARCHAR(255),
    -- DISPONIBLE, OCCUPE, PAUSE, ABSENT (enum Java stocké en texte)
                         statut          VARCHAR(20)  NOT NULL DEFAULT 'DISPONIBLE',
                         actif           BOOLEAN      NOT NULL DEFAULT TRUE,
                         CONSTRAINT fk_barbier_salon FOREIGN KEY (salon_id) REFERENCES salon (id),
    -- un numéro de fauteuil est unique à l'intérieur d'un même salon
                         CONSTRAINT uk_barbier_salon_fauteuil UNIQUE (salon_id, numero_fauteuil)
);

-- Une prestation du catalogue d'un salon (coupe, barbe, soin…)
CREATE TABLE prestation (
                            id            BIGINT       AUTO_INCREMENT PRIMARY KEY,
                            salon_id      BIGINT       NOT NULL,
                            nom           VARCHAR(100) NOT NULL,
    -- COUPE, BARBE, SOIN, FORFAIT (enum Java stocké en texte)
                            categorie     VARCHAR(20)  NOT NULL,
    -- DECIMAL et pas DOUBLE : pas d'erreur d'arrondi sur l'argent
                            prix          DECIMAL(8,2) NOT NULL,
    -- utilisée par file-service pour estimer le temps d'attente
                            duree_minutes INT          NOT NULL,
                            actif         BOOLEAN      NOT NULL DEFAULT TRUE,
                            CONSTRAINT fk_prestation_salon FOREIGN KEY (salon_id) REFERENCES salon (id),
    -- un nom de prestation est unique à l'intérieur d'un même salon
                            CONSTRAINT uk_prestation_salon_nom UNIQUE (salon_id, nom),
                            CONSTRAINT ck_prestation_prix CHECK (prix >= 0),
                            CONSTRAINT ck_prestation_duree CHECK (duree_minutes > 0)
);

-- Table de jointure : quelles prestations chaque barbier sait réaliser
CREATE TABLE barbier_prestation (
                                    barbier_id    BIGINT NOT NULL,
                                    prestation_id BIGINT NOT NULL,
    -- clé primaire composée : une association ne peut exister qu'une fois
                                    PRIMARY KEY (barbier_id, prestation_id),
                                    CONSTRAINT fk_bp_barbier FOREIGN KEY (barbier_id)
                                        REFERENCES barbier (id) ON DELETE CASCADE,
                                    CONSTRAINT fk_bp_prestation FOREIGN KEY (prestation_id)
                                        REFERENCES prestation (id) ON DELETE CASCADE
);