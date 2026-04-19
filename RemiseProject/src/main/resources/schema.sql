-- ============================================================
-- Script de création des tables
-- ============================================================

-- Table des tranches de remise
CREATE TABLE Remise (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    montant_min DOUBLE NOT NULL,
    montant_max DOUBLE NOT NULL,
    taux        DOUBLE NOT NULL
);

-- Table de traçabilité des calculs de remise
CREATE TABLE TRANSACTION (
    id             BIGINT    PRIMARY KEY AUTO_INCREMENT,
    date           TIMESTAMP NOT NULL,
    montant_avant  DOUBLE    NOT NULL,
    montant_apres  DOUBLE    NOT NULL,
    remise_id      BIGINT    REFERENCES REMISE(id)
);
