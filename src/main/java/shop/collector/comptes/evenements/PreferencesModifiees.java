package shop.collector.comptes.evenements;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Événement du topic compte.preferences-modifiees, lu par notifications.
 * L'email n'y figure que si l'acheteur accepte les notifications par email (minimisation des données).
 */
public record PreferencesModifiees(String compteId, Set<UUID> centresInteret, boolean nouvelArticle,
                                   boolean changementPrix, boolean parEmail, String email, Instant modifieLe) {
}
