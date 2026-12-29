-- US7 : centres d'intérêt (catégories) et types de notifications choisis par l'acheteur.
CREATE TABLE preferences (
    compte_id        VARCHAR(64) PRIMARY KEY,
    nouvel_article   BOOLEAN     NOT NULL,
    changement_prix  BOOLEAN     NOT NULL,
    par_email        BOOLEAN     NOT NULL,
    modifie_le       TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE centre_interet (
    compte_id    VARCHAR(64) NOT NULL REFERENCES preferences (compte_id) ON DELETE CASCADE,
    categorie_id UUID        NOT NULL,
    PRIMARY KEY (compte_id, categorie_id)
);
