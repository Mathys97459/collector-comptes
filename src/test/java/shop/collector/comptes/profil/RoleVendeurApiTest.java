package shop.collector.comptes.profil;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static shop.collector.comptes.Jetons.acheteur;
import static shop.collector.comptes.Jetons.vendeur;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import shop.collector.comptes.TestDeService;
import shop.collector.comptes.identite.AnnuaireIdentites;

/** Critères d'acceptation de l'US2 (Mathys97459/collector-app#9). */
@TestDeService
class RoleVendeurApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    CompteRepository comptes;

    @MockitoBean
    AnnuaireIdentites annuaire;

    @BeforeEach
    void vider() {
        comptes.deleteAll();
        reset(annuaire);
    }

    @Test
    void leMemeCompteDevientAcheteurEtVendeur() throws Exception {
        mvc.perform(post("/api/comptes/moi/vendeur").with(acheteur("a-1")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value("a-1"))
            .andExpect(jsonPath("$.vendeur").value(true))
            .andExpect(jsonPath("$.information").isNotEmpty());
        verify(annuaire).ajouterRole("a-1", "vendeur");

        // Avec le jeton suivant, le compte porte les deux rôles.
        mvc.perform(get("/api/comptes/moi").with(vendeur("a-1")))
            .andExpect(jsonPath("$.roles[0]").value("acheteur"))
            .andExpect(jsonPath("$.roles[1]").value("vendeur"))
            .andExpect(jsonPath("$.vendeur").value(true));
    }

    @Test
    void leProfilAfficheParticulier() throws Exception {
        mvc.perform(post("/api/comptes/moi/vendeur").with(acheteur("a-2")));

        mvc.perform(get("/api/comptes/moi").with(vendeur("a-2")))
            .andExpect(jsonPath("$.statut").value("particulier"));
    }

    @Test
    void lActivationRepeteeNAppelleKeycloakQuUneFois() throws Exception {
        mvc.perform(post("/api/comptes/moi/vendeur").with(acheteur("a-3")));
        mvc.perform(post("/api/comptes/moi/vendeur").with(vendeur("a-3"))).andExpect(status().isOk());

        verify(annuaire, times(1)).ajouterRole(any(), any());
    }

    @Test
    void siKeycloakEchoueLeCompteNeDevientPasVendeur() throws Exception {
        doThrow(new ResponseStatusException(HttpStatus.BAD_GATEWAY)).when(annuaire).ajouterRole(any(), any());

        mvc.perform(post("/api/comptes/moi/vendeur").with(acheteur("a-4"))).andExpect(status().isBadGateway());
        mvc.perform(get("/api/comptes/moi").with(acheteur("a-4"))).andExpect(jsonPath("$.vendeur").value(false));
    }

    @Test
    void unJetonEstObligatoire() throws Exception {
        mvc.perform(post("/api/comptes/moi/vendeur")).andExpect(status().isUnauthorized());
    }
}
