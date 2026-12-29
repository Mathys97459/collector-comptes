package shop.collector.comptes.profil;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Profil Collector d'un compte. L'identifiant est celui de Keycloak (claim sub) :
 * aucun mot de passe n'est stocké ici. Un vendeur reste identifié comme « particulier ».
 */
@Entity
@Table(name = "compte")
public class Compte {

    public static final String PARTICULIER = "PARTICULIER";

    @Id
    private String id;

    @Column(nullable = false)
    private String pseudo;

    @Column(nullable = false)
    private String statut;

    @Column(name = "vendeur_depuis")
    private Instant vendeurDepuis;

    @Column(name = "cree_le", nullable = false)
    private Instant creeLe;

    protected Compte() {
    }

    public Compte(String id, String pseudo) {
        this.id = id;
        this.pseudo = pseudo;
        this.statut = PARTICULIER;
        this.creeLe = Instant.now();
    }

    public void devenirVendeur() {
        if (vendeurDepuis == null) {
            vendeurDepuis = Instant.now();
        }
    }

    public boolean estVendeur() {
        return vendeurDepuis != null;
    }

    public String getId() {
        return id;
    }

    public String getPseudo() {
        return pseudo;
    }

    public String getStatut() {
        return statut;
    }

    public Instant getVendeurDepuis() {
        return vendeurDepuis;
    }
}
