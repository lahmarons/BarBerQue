-- =============================================================
-- V2 : données de démonstration
-- 2 salons pour montrer le fonctionnement multi-salons :
--   - salon 1 (Sousse) : 4 barbiers, 6 prestations
--   - salon 2 (Monastir) : 2 barbiers, 3 prestations
-- Les identifiants sont fixés pour pouvoir écrire les associations.
-- Prix en dinars tunisiens (DT).
-- =============================================================

-- ---------- Salons ----------
INSERT INTO salon (id, nom, adresse, ville, telephone, description, actif) VALUES
                                                                               (1, 'BarberFlow Sousse',   '12 avenue Habib Bourguiba', 'Sousse',   '73000001', 'Salon principal, ouvert 7j/7',         TRUE),
                                                                               (2, 'BarberFlow Monastir', '5 rue de la Marina',        'Monastir', '73000002', 'Petit salon, sans rendez-vous',        TRUE);

-- ---------- Prestations du salon 1 ----------
INSERT INTO prestation (id, salon_id, nom, categorie, prix, duree_minutes, actif) VALUES
                                                                                      (1, 1, 'Coupe classique',  'COUPE',   15.00, 20, TRUE),
                                                                                      (2, 1, 'Dégradé',          'COUPE',   20.00, 30, TRUE),
                                                                                      (3, 1, 'Taille de barbe',  'BARBE',   10.00, 15, TRUE),
                                                                                      (4, 1, 'Coupe + barbe',    'FORFAIT', 25.00, 40, TRUE),
                                                                                      (5, 1, 'Soin visage',      'SOIN',    20.00, 25, TRUE),
                                                                                      (6, 1, 'Coupe enfant',     'COUPE',   10.00, 15, TRUE);

-- ---------- Prestations du salon 2 ----------
-- « Coupe classique » existe aussi dans le salon 1 : c'est autorisé,
-- car l'unicité porte sur le couple (salon_id, nom)
INSERT INTO prestation (id, salon_id, nom, categorie, prix, duree_minutes, actif) VALUES
                                                                                      (7, 2, 'Coupe classique',  'COUPE',   12.00, 20, TRUE),
                                                                                      (8, 2, 'Taille de barbe',  'BARBE',    8.00, 15, TRUE),
                                                                                      (9, 2, 'Coupe + barbe',    'FORFAIT', 18.00, 35, TRUE);

-- ---------- Barbiers du salon 1 ----------
-- Aymen est en PAUSE : utile en démo pour montrer qu'un barbier
-- indisponible ne reçoit pas de nouveaux clients
INSERT INTO barbier (id, salon_id, nom, prenom, numero_fauteuil, photo_url, statut, actif) VALUES
                                                                                               (1, 1, 'Ben Ali',   'Mehdi',   1, NULL, 'DISPONIBLE', TRUE),
                                                                                               (2, 1, 'Trabelsi',  'Yassine', 2, NULL, 'DISPONIBLE', TRUE),
                                                                                               (3, 1, 'Jaziri',    'Karim',   3, NULL, 'DISPONIBLE', TRUE),
                                                                                               (4, 1, 'Gharbi',    'Aymen',   4, NULL, 'PAUSE',      TRUE);

-- ---------- Barbiers du salon 2 ----------
-- Fauteuils 1 et 2 réutilisés : autorisé, car l'unicité porte
-- sur le couple (salon_id, numero_fauteuil)
INSERT INTO barbier (id, salon_id, nom, prenom, numero_fauteuil, photo_url, statut, actif) VALUES
                                                                                               (5, 2, 'Mansour',   'Sami',    1, NULL, 'DISPONIBLE', TRUE),
                                                                                               (6, 2, 'Hammami',   'Walid',   2, NULL, 'DISPONIBLE', TRUE);

-- ---------- Compétences : qui sait faire quoi ----------
-- Chaque barbier n'est associé qu'à des prestations de SON salon
INSERT INTO barbier_prestation (barbier_id, prestation_id) VALUES
-- Mehdi : toutes les prestations du salon 1
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6),
-- Yassine : coupes et barbe, pas de soin ni de coupe enfant
(2, 1), (2, 2), (2, 3), (2, 4),
-- Karim : coupe classique, barbe, soin, enfant (pas de dégradé)
(3, 1), (3, 3), (3, 5), (3, 6),
-- Aymen : coupes et forfait
(4, 1), (4, 2), (4, 4),
-- Sami (salon 2) : tout le catalogue du salon 2
(5, 7), (5, 8), (5, 9),
-- Walid (salon 2) : pas de taille de barbe seule
(6, 7), (6, 9);