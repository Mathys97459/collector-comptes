package shop.collector.comptes.identite;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

/** Ajoute un rôle du royaume à un compte via l'API d'administration de Keycloak. */
@Component
public class AnnuaireKeycloak implements AnnuaireIdentites {

    private final RestClient http;
    private final KeycloakProperties config;

    public AnnuaireKeycloak(RestClient.Builder builder, KeycloakProperties config) {
        this.http = builder.baseUrl(config.url()).build();
        this.config = config;
    }

    @Override
    public void ajouterRole(String compteId, String role) {
        try {
            String jeton = jetonDeService();
            Map<?, ?> representation = http.get()
                .uri("/admin/realms/{r}/roles/{role}", config.royaume(), role)
                .headers(h -> h.setBearerAuth(jeton))
                .retrieve().body(Map.class);
            http.post()
                .uri("/admin/realms/{r}/users/{id}/role-mappings/realm", config.royaume(), compteId)
                .headers(h -> h.setBearerAuth(jeton))
                .contentType(MediaType.APPLICATION_JSON)
                .body(List.of(representation))
                .retrieve().toBodilessEntity();
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Le service d'identité ne répond pas", e);
        }
    }

    private String jetonDeService() {
        MultiValueMap<String, String> formulaire = new LinkedMultiValueMap<>();
        formulaire.add("grant_type", "client_credentials");
        formulaire.add("client_id", config.clientId());
        formulaire.add("client_secret", config.clientSecret());
        Map<?, ?> reponse = http.post()
            .uri("/realms/{r}/protocol/openid-connect/token", config.royaume())
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(formulaire)
            .retrieve().body(Map.class);
        return (String) reponse.get("access_token");
    }
}
