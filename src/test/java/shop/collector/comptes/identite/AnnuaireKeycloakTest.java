package shop.collector.comptes.identite;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

/** Échanges avec l'API d'administration Keycloak, simulée. */
class AnnuaireKeycloakTest {

    private MockRestServiceServer keycloak;
    private AnnuaireKeycloak annuaire;

    @BeforeEach
    void preparer() {
        RestClient.Builder builder = RestClient.builder();
        keycloak = MockRestServiceServer.bindTo(builder).build();
        annuaire = new AnnuaireKeycloak(builder,
            new KeycloakProperties("http://kc.test", "collector", "collector-comptes", "secret"));
    }

    @Test
    void ajouteLeRoleAvecLeJetonDuCompteDeService() {
        keycloak.expect(requestTo("http://kc.test/realms/collector/protocol/openid-connect/token"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(content().string(org.hamcrest.Matchers.containsString("grant_type=client_credentials")))
            .andRespond(withSuccess("{\"access_token\":\"jeton-service\"}", MediaType.APPLICATION_JSON));
        keycloak.expect(requestTo("http://kc.test/admin/realms/collector/roles/vendeur"))
            .andExpect(header("Authorization", "Bearer jeton-service"))
            .andRespond(withSuccess("{\"id\":\"r-1\",\"name\":\"vendeur\"}", MediaType.APPLICATION_JSON));
        keycloak.expect(requestTo("http://kc.test/admin/realms/collector/users/u-1/role-mappings/realm"))
            .andExpect(method(HttpMethod.POST))
            .andExpect(content().json("[{\"id\":\"r-1\",\"name\":\"vendeur\"}]"))
            .andRespond(withSuccess());

        annuaire.ajouterRole("u-1", "vendeur");

        keycloak.verify();
    }

    @Test
    void uneErreurKeycloakDevientUne502() {
        keycloak.expect(requestTo("http://kc.test/realms/collector/protocol/openid-connect/token"))
            .andRespond(withServerError());

        assertThatThrownBy(() -> annuaire.ajouterRole("u-1", "vendeur")).isInstanceOf(ResponseStatusException.class);
    }
}
