package org.example.projet_lutins_service_transport.dto;

import org.example.projet_lutins_service_transport.entite.StatutTournee;
import org.example.projet_lutins_service_transport.entite.Tournee;
import org.example.projet_lutins_service_transport.messaging.ColisRef;

import java.time.LocalDateTime;
import java.util.List;

public record TourneeDto(Long id, String zone, StatutTournee statut, LocalDateTime dateDebut,
                         LocalDateTime dateFin, List<ColisRef> colis) {

    public static TourneeDto de(Tournee tournee, List<ColisRef> colis) {
        return new TourneeDto(tournee.getId(), tournee.getZone(), tournee.getStatut(),
                tournee.getDateDebut(), tournee.getDateFin(), colis);
    }
}
