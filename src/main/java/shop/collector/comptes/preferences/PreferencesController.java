package shop.collector.comptes.preferences;

import java.util.Set;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import shop.collector.comptes.evenements.PreferencesModifiees;
import shop.collector.comptes.evenements.PublieurEvenements;
import shop.collector.comptes.evenements.Topics;

/** US7 : centres d'intérêt et types de notifications de l'acheteur connecté. */
@RestController
@RequestMapping("/api/comptes/moi/preferences")
public class PreferencesController {

    public record PreferencesVue(@NotNull @Size(max = 50) Set<@NotNull UUID> centresInteret,
                                 boolean nouvelArticle, boolean changementPrix, boolean parEmail) {
        static PreferencesVue de(Preferences p) {
            return new PreferencesVue(p.getCentresInteret(), p.isNouvelArticle(), p.isChangementPrix(), p.isParEmail());
        }
    }

    private final PreferencesRepository preferences;
    private final PublieurEvenements evenements;

    public PreferencesController(PreferencesRepository preferences, PublieurEvenements evenements) {
        this.preferences = preferences;
        this.evenements = evenements;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public PreferencesVue lire(JwtAuthenticationToken jeton) {
        return PreferencesVue.de(preferences.findById(jeton.getName()).orElseGet(() -> new Preferences(jeton.getName())));
    }

    @PutMapping
    @Transactional
    public PreferencesVue modifier(JwtAuthenticationToken jeton, @Valid @RequestBody PreferencesVue demande) {
        Preferences p = preferences.findById(jeton.getName())
            .orElseGet(() -> preferences.save(new Preferences(jeton.getName())));
        p.modifier(demande.centresInteret(), demande.nouvelArticle(), demande.changementPrix(), demande.parEmail());
        Object email = jeton.getToken().getClaims().get("email");
        evenements.publier(Topics.PREFERENCES_MODIFIEES, p.getCompteId(), new PreferencesModifiees(
            p.getCompteId(), p.getCentresInteret(), p.isNouvelArticle(), p.isChangementPrix(), p.isParEmail(),
            p.isParEmail() && email != null ? email.toString() : null, p.getModifieLe()));
        return PreferencesVue.de(p);
    }
}
