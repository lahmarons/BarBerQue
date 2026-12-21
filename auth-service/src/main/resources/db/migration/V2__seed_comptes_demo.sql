-- =============================================================
-- V2 : comptes de démonstration (mots de passe hachés en BCrypt)
--   admin@barberflow.tn   / Admin@2026    (ADMIN)
--   mehdi@barberflow.tn   / Barbier@2026  (BARBIER, salon 1, barbier 1)
--   yassine@barberflow.tn / Barbier@2026  (BARBIER, salon 1, barbier 2)
-- Comptes de démo uniquement : à changer pour un vrai déploiement.
-- =============================================================
INSERT INTO utilisateur (nom, email, mot_de_passe, role, salon_id, barbier_id, actif, date_creation) VALUES
('Administrateur',  'admin@barberflow.tn',   '$2a$10$2J7ZHmJE0qLdDH.nNUB2SeD1ifxBBjtHUzJN0nmNbz7Gh6sXLRD5W', 'ADMIN',   NULL, NULL, TRUE, NOW()),
('Mehdi Ben Ali',   'mehdi@barberflow.tn',   '$2a$10$uSxx/vxNgScZsbq.md9j.OKaEuvgb0EuxV8EUWV0KAuBNlLlXmDxm', 'BARBIER', 1,    1,    TRUE, NOW()),
('Yassine Trabelsi','yassine@barberflow.tn', '$2a$10$uSxx/vxNgScZsbq.md9j.OKaEuvgb0EuxV8EUWV0KAuBNlLlXmDxm', 'BARBIER', 1,    2,    TRUE, NOW());
