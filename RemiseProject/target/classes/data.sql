-- ============================================================
-- Script de peuplement de la table Remise
-- Définit les tranches de remise en fonction du montant
-- ============================================================

--  Tranche 1 :   0 DH ≤ montant < 1000 DH  → 0%  de remise
INSERT INTO Remise (montant_min, montant_max, taux) VALUES (0,      999.99,  0.00);

--  Tranche 2 : 1000 DH ≤ montant < 5000 DH  → 5%  de remise
INSERT INTO Remise (montant_min, montant_max, taux) VALUES (1000,   4999.99, 0.05);

--  Tranche 3 : 5000 DH ≤ montant < 10000 DH → 10% de remise
INSERT INTO Remise (montant_min, montant_max, taux) VALUES (5000,   9999.99, 0.10);

--  Tranche 4 : montant ≥ 10000 DH            → 15% de remise
INSERT INTO Remise (montant_min, montant_max, taux) VALUES (10000,  999999,  0.15);
