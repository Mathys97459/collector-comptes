package shop.collector.comptes.profil;

import java.time.Instant;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import shop.collector.comptes.securite.RolesKeycloak;

/** Espace personnel : profil du compte connecté et activation du rôle vendeur (US2). */
@RestController
@RequestMapping("/api/comptes/moi")
public class CompteController {

    public record ProfilVue(String id, String pseudo, String statut, List<String> roles, boolean vendeur,
                            Instant vendeurDepuis, String information) {
    }

    private final CompteService service;

    public CompteController(CompteService service) {
        this.service = service;
    }

    private static String pseudo(JwtAuthenticationToken jeton) {
        Object pseudo = jeton.getToken().getClaims().get("preferred_username");
        return pseudo == null ? jeton.getName() : pseudo.toString();
    }

    private static List<String> roles(Authentication jeton) {
        Collection<? extends GrantedAuthority> autorites = jeton.getAuthorities();
        return autorites.stream().map(GrantedAuthority::getAuthority)
            .filter(a -> a.startsWith("ROLE_")).map(a -> a.substring(5)).sorted().toList();
    }

    @GetMapping
    public ProfilVue moi(JwtAuthenticationToken jeton) {
        Compte compte = service.profil(jeton.getName(), pseudo(jeton));
        return vue(compte, roles(jeton), null);
    }

    @PostMapping("/vendeur")
    public ProfilVue devenirVendeur(JwtAuthenticationToken jeton) {
        Compte compte = service.activerVendeur(jeton.getName(), pseudo(jeton));
        List<String> roles = roles(jeton);
        String information = roles.contains(RolesKeycloak.VENDEUR) ? null
            : "Rôle vendeur ajouté : il sera présent dans votre prochain jeton (rafraîchissement ou reconnexion).";
        return vue(compte, roles, information);
    }

    private static ProfilVue vue(Compte c, List<String> roles, String information) {
        return new ProfilVue(c.getId(), c.getPseudo(), c.getStatut().toLowerCase(), roles, c.estVendeur(),
            c.getVendeurDepuis(), information);
    }
}
