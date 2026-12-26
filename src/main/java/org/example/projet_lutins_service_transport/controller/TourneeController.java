package org.example.projet_lutins_service_transport.controller;

import jakarta.validation.Valid;
import org.example.projet_lutins_service_transport.dto.DemandeTournee;
import org.example.projet_lutins_service_transport.dto.TourneeDto;
import org.example.projet_lutins_service_transport.entite.StatutTournee;
import org.example.projet_lutins_service_transport.service.TransportService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Tournees des traineaux : demarrage et fin par le responsable Transport. */
@RestController
@RequestMapping("/tournees")
public class TourneeController {

    private final TransportService transportService;

    public TourneeController(TransportService transportService) {
        this.transportService = transportService;
    }

    /** POST /tournees {"zone":"EU"} : 201, ou 409 si la zone est bloquee / le traineau deja parti. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TourneeDto demarrer(@Valid @RequestBody DemandeTournee demande) {
        return transportService.demarrerTournee(demande.zone());
    }

    /** POST /tournees/{id}/fin : le traineau est rentre, les colis sont livres. */
    @PostMapping("/{id}/fin")
    public TourneeDto terminer(@PathVariable Long id) {
        return transportService.terminerTournee(id);
    }

    /** GET /tournees?statut=EN_COURS&zone=EU (filtres facultatifs). */
    @GetMapping
    public List<TourneeDto> lister(@RequestParam(required = false) StatutTournee statut,
                                   @RequestParam(required = false) String zone) {
        return transportService.listerTournees(statut, zone);
    }

    @GetMapping("/{id}")
    public TourneeDto parId(@PathVariable Long id) {
        return transportService.tourneeParId(id);
    }
}
