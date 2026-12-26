package org.example.projet_lutins_service_transport.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Recu de Logistique (logistique.colis.pret). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ColisPret(Long colisId, Long commandeId, Long enfantId, String zone) {
}
