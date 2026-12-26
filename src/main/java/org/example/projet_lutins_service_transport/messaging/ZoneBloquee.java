package org.example.projet_lutins_service_transport.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Publie (transport.zone.bloquee). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ZoneBloquee(String zone) {
}
