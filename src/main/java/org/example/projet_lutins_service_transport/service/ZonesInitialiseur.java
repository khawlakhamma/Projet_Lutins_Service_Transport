package org.example.projet_lutins_service_transport.service;

import org.example.projet_lutins_service_transport.entite.Zone;
import org.example.projet_lutins_service_transport.repository.ZoneRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Au demarrage, cree les cinq zones (un traineau chacune) si elles n'existent pas encore. */
@Component
public class ZonesInitialiseur implements ApplicationRunner {

    private final ZoneRepository zoneRepository;

    public ZonesInitialiseur(ZoneRepository zoneRepository) {
        this.zoneRepository = zoneRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (String code : TransportService.ZONES) {
            if (!zoneRepository.existsById(code)) {
                zoneRepository.save(new Zone(code));
            }
        }
    }
}
