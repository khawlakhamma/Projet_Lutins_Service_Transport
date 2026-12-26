package org.example.projet_lutins_service_transport.repository;

import org.example.projet_lutins_service_transport.entite.ColisATransporter;
import org.example.projet_lutins_service_transport.entite.StatutColisTransport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ColisATransporterRepository extends JpaRepository<ColisATransporter, Long> {

    boolean existsByIdColis(Long idColis);

    List<ColisATransporter> findByZoneAndStatutOrderByIdColis(String zone, StatutColisTransport statut);

    long countByZoneAndStatut(String zone, StatutColisTransport statut);

    List<ColisATransporter> findByIdTourneeOrderByIdColis(Long idTournee);
}
