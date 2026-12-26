package org.example.projet_lutins_service_transport.dto;

import jakarta.validation.constraints.NotBlank;

/** Corps de POST /tournees : {"zone":"EU"}. */
public record DemandeTournee(@NotBlank String zone) {
}
