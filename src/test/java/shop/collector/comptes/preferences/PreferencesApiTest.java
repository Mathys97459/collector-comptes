package shop.collector.comptes.preferences;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static shop.collector.comptes.Jetons.acheteur;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import shop.collector.comptes.EcouteKafka;
import shop.collector.comptes.TestDeService;
import shop.collector.comptes.evenements.Topics;
import shop.collector.comptes.securite.RolesKeycloak;

/** Critères d'acceptation de l'US7 (Mathys97459/collector-app#14). */
@TestDeService
class PreferencesApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    EmbeddedKafkaBroker broker;

    private static MockHttpServletRequestBuilder modification(String json) {
        return put("/api/comptes/moi/preferences").contentType(MediaType.APPLICATION_JSON).content(json);
    }

    @Test
    void parDefautToutesLesNotificationsSontActives() throws Exception {
        mvc.perform(get("/api/comptes/moi/preferences").with(acheteur("p-1")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.centresInteret").isEmpty())
            .andExpect(jsonPath("$.nouvelArticle").value(true))
            .andExpect(jsonPath("$.changementPrix").value(true));
    }

    @Test
    void lesPreferencesSontEnregistreesModifiablesEtDiffusees() throws Exception {
        UUID vinyles = UUID.randomUUID();
        var avecEmail = jwt().jwt(j -> j.subject("p-2").claim("email", "bruno@collector.test")
            .claim("realm_access", Map.of("roles", List.of("acheteur")))).authorities(RolesKeycloak::extraire);

        mvc.perform(modification("""
                {"centresInteret":["%s"],"nouvelArticle":true,"changementPrix":false,"parEmail":true}""".formatted(vinyles))
                .with(avecEmail))
            .andExpect(status().isOk());
        mvc.perform(get("/api/comptes/moi/preferences").with(acheteur("p-2")))
            .andExpect(jsonPath("$.centresInteret[0]").value(vinyles.toString()))
            .andExpect(jsonPath("$.changementPrix").value(false));

        String evenement = EcouteKafka.attendre(broker, Topics.PREFERENCES_MODIFIEES, "p-2").orElseThrow();
        assertThat(JsonPath.<Boolean>read(evenement, "$.changementPrix")).isFalse();
        assertThat(JsonPath.<String>read(evenement, "$.email")).isEqualTo("bruno@collector.test");
    }

    @Test
    void sansEmailAccepteLAdresseNeCirculePas() throws Exception {
        mvc.perform(modification("{\"centresInteret\":[],\"nouvelArticle\":true,\"changementPrix\":true,\"parEmail\":false}")
            .with(acheteur("p-3"))).andExpect(status().isOk());

        String evenement = EcouteKafka.attendre(broker, Topics.PREFERENCES_MODIFIEES, "p-3").orElseThrow();
        assertThat(JsonPath.<Object>read(evenement, "$.email")).isNull();
    }

    @Test
    void uneListeDeCentresAbsenteEstRefusee() throws Exception {
        mvc.perform(modification("{\"nouvelArticle\":true}").with(acheteur("p-4"))).andExpect(status().isBadRequest());
    }

    @Test
    void unJetonEstObligatoire() throws Exception {
        mvc.perform(get("/api/comptes/moi/preferences")).andExpect(status().isUnauthorized());
    }
}
