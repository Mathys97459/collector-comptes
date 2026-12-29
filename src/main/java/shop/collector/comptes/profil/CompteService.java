package shop.collector.comptes.profil;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import shop.collector.comptes.identite.AnnuaireIdentites;
import shop.collector.comptes.securite.RolesKeycloak;

@Service
public class CompteService {

    private final CompteRepository comptes;
    private final AnnuaireIdentites annuaire;

    public CompteService(CompteRepository comptes, AnnuaireIdentites annuaire) {
        this.comptes = comptes;
        this.annuaire = annuaire;
    }

    /** Crée le profil Collector à la première visite d'un compte Keycloak. */
    @Transactional
    public Compte profil(String compteId, String pseudo) {
        return comptes.findById(compteId).orElseGet(() -> comptes.save(new Compte(compteId, pseudo)));
    }

    /**
     * US2 : le même compte devient aussi vendeur. Le rôle est ajouté dans Keycloak d'abord :
     * si Keycloak refuse, le profil n'est pas modifié. L'opération peut être répétée sans effet de bord.
     */
    @Transactional
    public Compte activerVendeur(String compteId, String pseudo) {
        Compte compte = profil(compteId, pseudo);
        if (!compte.estVendeur()) {
            annuaire.ajouterRole(compteId, RolesKeycloak.VENDEUR);
            compte.devenirVendeur();
        }
        return compte;
    }
}
