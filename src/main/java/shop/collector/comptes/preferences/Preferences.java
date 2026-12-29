package shop.collector.comptes.preferences;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

/** Par défaut, toutes les notifications sont actives et aucun centre d'intérêt n'est choisi. */
@Entity
@Table(name = "preferences")
public class Preferences {

    @Id
    @Column(name = "compte_id")
    private String compteId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "centre_interet", joinColumns = @JoinColumn(name = "compte_id"))
    @Column(name = "categorie_id")
    private Set<UUID> centresInteret = new HashSet<>();

    @Column(name = "nouvel_article", nullable = false)
    private boolean nouvelArticle = true;

    @Column(name = "changement_prix", nullable = false)
    private boolean changementPrix = true;

    @Column(name = "par_email", nullable = false)
    private boolean parEmail = true;

    @Column(name = "modifie_le", nullable = false)
    private Instant modifieLe;

    protected Preferences() {
    }

    public Preferences(String compteId) {
        this.compteId = compteId;
        this.modifieLe = Instant.now();
    }

    public void modifier(Set<UUID> centres, boolean nouvelArticle, boolean changementPrix, boolean parEmail) {
        this.centresInteret.clear();
        this.centresInteret.addAll(centres);
        this.nouvelArticle = nouvelArticle;
        this.changementPrix = changementPrix;
        this.parEmail = parEmail;
        this.modifieLe = Instant.now();
    }

    public String getCompteId() {
        return compteId;
    }

    public Set<UUID> getCentresInteret() {
        return Set.copyOf(centresInteret);
    }

    public boolean isNouvelArticle() {
        return nouvelArticle;
    }

    public boolean isChangementPrix() {
        return changementPrix;
    }

    public boolean isParEmail() {
        return parEmail;
    }

    public Instant getModifieLe() {
        return modifieLe;
    }
}
