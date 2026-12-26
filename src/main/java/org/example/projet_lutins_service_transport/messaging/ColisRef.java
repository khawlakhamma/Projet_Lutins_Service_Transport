package org.example.projet_lutins_service_transport.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ColisRef(Long colisId, Long commandeId) {
}
