-- US2 : profil Collector d'un compte Keycloak. Le vendeur reste un particulier.
CREATE TABLE compte (
    id             VARCHAR(64)  PRIMARY KEY,
    pseudo         VARCHAR(80)  NOT NULL,
    statut         VARCHAR(20)  NOT NULL,
    vendeur_depuis TIMESTAMP WITH TIME ZONE,
    cree_le        TIMESTAMP WITH TIME ZONE NOT NULL
);
