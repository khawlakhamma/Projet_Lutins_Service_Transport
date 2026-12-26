package org.example.projet_lutins_service_transport.messaging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Publie (transport.zone.debloquee). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ZoneDebloquee(String zone) {
}
