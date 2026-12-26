package org.example.projet_lutins_service_transport.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Publie (transport.tournee.terminee) : les colis de la tournee sont livres. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TourneeTerminee(Long tourneeId, String zone, List<ColisRef> colis) {
}
