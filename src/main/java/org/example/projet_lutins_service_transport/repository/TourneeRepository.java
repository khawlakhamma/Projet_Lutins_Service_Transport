package org.example.projet_lutins_service_transport.repository;

import org.example.projet_lutins_service_transport.entite.StatutTournee;
import org.example.projet_lutins_service_transport.entite.Tournee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TourneeRepository extends JpaRepository<Tournee, Long> {

    boolean existsByZoneAndStatut(String zone, StatutTournee statut);
}
