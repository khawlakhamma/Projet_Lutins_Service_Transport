package org.example.projet_lutins_service_transport.controller;

import org.example.projet_lutins_service_transport.dto.ZoneDto;
import org.example.projet_lutins_service_transport.service.TransportService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Etat des zones et blocage / deblocage par le responsable Transport. */
@RestController
@RequestMapping("/zones")
public class ZoneController {

    private final TransportService transportService;

    public ZoneController(TransportService transportService) {
        this.transportService = transportService;
    }

    @GetMapping
    public List<ZoneDto> lister() {
        return transportService.listerZones();
    }

    @PostMapping("/{code}/blocage")
    public ZoneDto bloquer(@PathVariable String code) {
        return transportService.bloquerZone(code);
    }

    @PostMapping("/{code}/deblocage")
    public ZoneDto debloquer(@PathVariable String code) {
        return transportService.debloquerZone(code);
    }
}
