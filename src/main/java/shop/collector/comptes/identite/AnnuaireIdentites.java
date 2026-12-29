package shop.collector.comptes.identite;

/** Fournisseur d'identité (Keycloak en v1). Interface pour pouvoir en changer sans toucher au métier. */
public interface AnnuaireIdentites {

    void ajouterRole(String compteId, String role);
}
