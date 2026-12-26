package org.example.projet_lutins_service_transport.dto;

/** Etat d'une zone : bloquee ou non, traineau en tournee ou non, nombre de colis qui attendent. */
public record ZoneDto(String code, boolean bloquee, boolean traineauEnTournee, long colisEnAttente) {
}
