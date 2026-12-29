package shop.collector.comptes.identite;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Accès à l'API d'administration de Keycloak par le compte de service du client collector-comptes,
 * limité aux droits manage-users et view-realm du royaume collector.
 */
@ConfigurationProperties("comptes.keycloak")
public record KeycloakProperties(String url, String royaume, String clientId, String clientSecret) {
}
