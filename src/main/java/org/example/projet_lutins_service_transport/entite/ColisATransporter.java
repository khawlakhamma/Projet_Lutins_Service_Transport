package org.example.projet_lutins_service_transport.entite;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Colis connu de Transport apres reception de ColisPret. Seules les references necessaires au
 * transport sont conservees (le contenu du colis reste dans le service Logistique).
 */
@Entity
public class ColisATransporter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant du colis dans le service Logistique (simple reference, pas de jointure). */
    @Column(nullable = false, unique = true)
    private Long idColis;

    private Long idCommande;
    private Long idEnfant;

    @Column(nullable = false)
    private String zone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutColisTransport statut;

    /** Tournee qui emporte le colis (identifiant local, vide tant que le colis attend). */
    private Long idTournee;

    protected ColisATransporter() {
        // requis par JPA
    }

    public ColisATransporter(Long idColis, Long idCommande, Long idEnfant, String zone) {
        this.idColis = idColis;
        this.idCommande = idCommande;
        this.idEnfant = idEnfant;
        this.zone = zone;
        this.statut = StatutColisTransport.EN_ATTENTE;
    }

    public void embarquer(Long idTournee) {
        this.statut = StatutColisTransport.EN_TOURNEE;
        this.idTournee = idTournee;
    }

    public void livrer() {
        this.statut = StatutColisTransport.LIVRE;
    }

    public Long getId() {
        return id;
    }

    public Long getIdColis() {
        return idColis;
    }

    public Long getIdCommande() {
        return idCommande;
    }

    public Long getIdEnfant() {
        return idEnfant;
    }

    public String getZone() {
        return zone;
    }

    public StatutColisTransport getStatut() {
        return statut;
    }

    public Long getIdTournee() {
        return idTournee;
    }
}
