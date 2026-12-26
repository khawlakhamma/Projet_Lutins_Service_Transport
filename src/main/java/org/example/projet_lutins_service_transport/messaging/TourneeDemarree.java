package org.example.projet_lutins_service_transport.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/** Publie (transport.tournee.demarree) : lu par Logistique et Commandes. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record TourneeDemarree(Long tourneeId, String zone, List<ColisRef> colis) {
}
