package org.example.projet_lutins_service_transport.entite;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

/** Une tournee du traineau d'une zone : elle emporte tous les colis en attente de la zone. */
@Entity
public class Tournee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String zone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutTournee statut;

    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;

    protected Tournee() {
        // requis par JPA
    }

    public Tournee(String zone, LocalDateTime dateDebut) {
        this.zone = zone;
        this.dateDebut = dateDebut;
        this.statut = StatutTournee.EN_COURS;
    }

    public void terminer(LocalDateTime quand) {
        this.statut = StatutTournee.TERMINEE;
        this.dateFin = quand;
    }

    public Long getId() {
        return id;
    }

    public String getZone() {
        return zone;
    }

    public StatutTournee getStatut() {
        return statut;
    }

    public LocalDateTime getDateDebut() {
        return dateDebut;
    }

    public LocalDateTime getDateFin() {
        return dateFin;
    }
}
