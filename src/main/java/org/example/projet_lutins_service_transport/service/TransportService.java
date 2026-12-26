package org.example.projet_lutins_service_transport.service;

import org.example.projet_lutins_service_transport.dto.TourneeDto;
import org.example.projet_lutins_service_transport.dto.ZoneDto;
import org.example.projet_lutins_service_transport.entite.ColisATransporter;
import org.example.projet_lutins_service_transport.entite.StatutColisTransport;
import org.example.projet_lutins_service_transport.entite.StatutTournee;
import org.example.projet_lutins_service_transport.entite.Tournee;
import org.example.projet_lutins_service_transport.entite.Zone;
import org.example.projet_lutins_service_transport.messaging.ColisPret;
import org.example.projet_lutins_service_transport.messaging.ColisRef;
import org.example.projet_lutins_service_transport.messaging.EvenementPublisher;
import org.example.projet_lutins_service_transport.messaging.TourneeDemarree;
import org.example.projet_lutins_service_transport.messaging.TourneeTerminee;
import org.example.projet_lutins_service_transport.messaging.ZoneBloquee;
import org.example.projet_lutins_service_transport.messaging.ZoneDebloquee;
import org.example.projet_lutins_service_transport.repository.ColisATransporterRepository;
import org.example.projet_lutins_service_transport.repository.TourneeRepository;
import org.example.projet_lutins_service_transport.repository.ZoneRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/** Logique metier du service Transport : un traineau par zone, tournees, blocage des zones. */
@Service
public class TransportService {

    private static final Logger log = LoggerFactory.getLogger(TransportService.class);

    /** Les cinq zones desservies (un traineau chacune). */
    public static final List<String> ZONES = List.of("AF", "EU", "AM", "AS", "OC");

    private final ZoneRepository zoneRepository;
    private final TourneeRepository tourneeRepository;
    private final ColisATransporterRepository colisRepository;
    private final EvenementPublisher publisher;

    public TransportService(ZoneRepository zoneRepository,
                            TourneeRepository tourneeRepository,
                            ColisATransporterRepository colisRepository,
                            EvenementPublisher publisher) {
        this.zoneRepository = zoneRepository;
        this.tourneeRepository = tourneeRepository;
        this.colisRepository = colisRepository;
        this.publisher = publisher;
    }

    // ------------------------------------------------------------------ message recu

    /** Un colis est pret : il attend le prochain depart du traineau de sa zone. */
    @Transactional
    public void colisPret(ColisPret message) {
        if (message.colisId() == null || message.zone() == null) {
            throw new IllegalArgumentException("colisId ou zone manquant");
        }
        String zone = normaliser(message.zone());
        if (!ZONES.contains(zone)) {
            throw new IllegalArgumentException("Zone inconnue : " + message.zone());
        }
        if (colisRepository.existsByIdColis(message.colisId())) {
            log.info("Colis {} deja connu : message ignore", message.colisId());
            return;
        }
        colisRepository.save(new ColisATransporter(message.colisId(), message.commandeId(),
                message.enfantId(), zone));
        log.info("Colis {} en attente de depart (zone {})", message.colisId(), zone);
    }

    // ------------------------------------------------------------------ actions des responsables (REST)

    /** Le traineau de la zone part avec tous les colis en attente. */
    @Transactional
    public TourneeDto demarrerTournee(String codeZone) {
        Zone zone = zoneOuErreur(codeZone);
        String code = zone.getCode();
        if (zone.isBloquee()) {
            throw new ConflitException("Zone " + code + " bloquee : depart impossible");
        }
        if (tourneeRepository.existsByZoneAndStatut(code, StatutTournee.EN_COURS)) {
            throw new ConflitException("Le traineau de la zone " + code + " est deja en tournee");
        }
        List<ColisATransporter> colis =
                colisRepository.findByZoneAndStatutOrderByIdColis(code, StatutColisTransport.EN_ATTENTE);
        if (colis.isEmpty()) {
            throw new ConflitException("Aucun colis en attente pour la zone " + code);
        }
        Tournee tournee = tourneeRepository.save(new Tournee(code, LocalDateTime.now()));
        colis.forEach(c -> c.embarquer(tournee.getId()));
        colisRepository.saveAll(colis);

        List<ColisRef> refs = versRefs(colis);
        TourneeDemarree evenement = new TourneeDemarree(tournee.getId(), code, refs);
        log.info("Tournee {} demarree (zone {}, {} colis)", tournee.getId(), code, refs.size());
        apresCommit(() -> publisher.publierTourneeDemarree(evenement));
        return TourneeDto.de(tournee, refs);
    }

    /** Le traineau est rentre : les colis de la tournee sont livres. */
    @Transactional
    public TourneeDto terminerTournee(Long id) {
        Tournee tournee = tourneeRepository.findById(id)
                .orElseThrow(() -> new IntrouvableException("Tournee " + id + " inconnue"));
        if (tournee.getStatut() != StatutTournee.EN_COURS) {
            throw new ConflitException("Tournee " + id + " deja terminee");
        }
        tournee.terminer(LocalDateTime.now());
        tourneeRepository.save(tournee);
        List<ColisATransporter> colis = colisRepository.findByIdTourneeOrderByIdColis(id);
        colis.forEach(ColisATransporter::livrer);
        colisRepository.saveAll(colis);

        List<ColisRef> refs = versRefs(colis);
        TourneeTerminee evenement = new TourneeTerminee(tournee.getId(), tournee.getZone(), refs);
        log.info("Tournee {} terminee (zone {}, {} colis livres)", id, tournee.getZone(), refs.size());
        apresCommit(() -> publisher.publierTourneeTerminee(evenement));
        return TourneeDto.de(tournee, refs);
    }

    /** Bloque une zone (aucun depart tant qu'elle est bloquee). Sans effet si deja bloquee. */
    @Transactional
    public ZoneDto bloquerZone(String codeZone) {
        Zone zone = zoneOuErreur(codeZone);
        if (!zone.isBloquee()) {
            zone.bloquer();
            zoneRepository.save(zone);
            log.info("Zone {} bloquee", zone.getCode());
            ZoneBloquee evenement = new ZoneBloquee(zone.getCode());
            apresCommit(() -> publisher.publierZoneBloquee(evenement));
        }
        return versZoneDto(zone);
    }

    /** Debloque une zone. Sans effet si elle n'est pas bloquee. */
    @Transactional
    public ZoneDto debloquerZone(String codeZone) {
        Zone zone = zoneOuErreur(codeZone);
        if (zone.isBloquee()) {
            zone.debloquer();
            zoneRepository.save(zone);
            log.info("Zone {} debloquee", zone.getCode());
            ZoneDebloquee evenement = new ZoneDebloquee(zone.getCode());
            apresCommit(() -> publisher.publierZoneDebloquee(evenement));
        }
        return versZoneDto(zone);
    }

    // ------------------------------------------------------------------ consultations REST

    @Transactional(readOnly = true)
    public List<ZoneDto> listerZones() {
        return zoneRepository.findAll().stream()
                .sorted((a, b) -> a.getCode().compareTo(b.getCode()))
                .map(this::versZoneDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TourneeDto> listerTournees(StatutTournee statut, String zone) {
        return tourneeRepository.findAll().stream()
                .filter(t -> statut == null || t.getStatut() == statut)
                .filter(t -> zone == null || zone.equalsIgnoreCase(t.getZone()))
                .map(this::versDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public TourneeDto tourneeParId(Long id) {
        return tourneeRepository.findById(id).map(this::versDto)
                .orElseThrow(() -> new IntrouvableException("Tournee " + id + " inconnue"));
    }

    // ------------------------------------------------------------------ interne

    private Zone zoneOuErreur(String code) {
        String normalise = normaliser(code);
        return zoneRepository.findById(normalise)
                .orElseThrow(() -> new IntrouvableException("Zone " + code + " inconnue"));
    }

    private static String normaliser(String code) {
        return code == null ? null : code.trim().toUpperCase(Locale.ROOT);
    }

    private ZoneDto versZoneDto(Zone zone) {
        return new ZoneDto(zone.getCode(), zone.isBloquee(),
                tourneeRepository.existsByZoneAndStatut(zone.getCode(), StatutTournee.EN_COURS),
                colisRepository.countByZoneAndStatut(zone.getCode(), StatutColisTransport.EN_ATTENTE));
    }

    private TourneeDto versDto(Tournee tournee) {
        return TourneeDto.de(tournee, versRefs(colisRepository.findByIdTourneeOrderByIdColis(tournee.getId())));
    }

    private static List<ColisRef> versRefs(List<ColisATransporter> colis) {
        return colis.stream().map(c -> new ColisRef(c.getIdColis(), c.getIdCommande())).toList();
    }

    /** On ne publie qu'une fois la transaction validee, pour ne jamais annoncer un fait non enregistre. */
    private void apresCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }
}
