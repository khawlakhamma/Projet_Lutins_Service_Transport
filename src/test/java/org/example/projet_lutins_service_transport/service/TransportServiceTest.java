package org.example.projet_lutins_service_transport.service;

import org.example.projet_lutins_service_transport.dto.TourneeDto;
import org.example.projet_lutins_service_transport.entite.ColisATransporter;
import org.example.projet_lutins_service_transport.entite.StatutColisTransport;
import org.example.projet_lutins_service_transport.entite.StatutTournee;
import org.example.projet_lutins_service_transport.entite.Tournee;
import org.example.projet_lutins_service_transport.entite.Zone;
import org.example.projet_lutins_service_transport.messaging.ColisPret;
import org.example.projet_lutins_service_transport.messaging.EvenementPublisher;
import org.example.projet_lutins_service_transport.messaging.TourneeDemarree;
import org.example.projet_lutins_service_transport.messaging.TourneeTerminee;
import org.example.projet_lutins_service_transport.messaging.ZoneBloquee;
import org.example.projet_lutins_service_transport.messaging.ZoneDebloquee;
import org.example.projet_lutins_service_transport.repository.ColisATransporterRepository;
import org.example.projet_lutins_service_transport.repository.TourneeRepository;
import org.example.projet_lutins_service_transport.repository.ZoneRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransportServiceTest {

    @Mock
    private ZoneRepository zoneRepository;
    @Mock
    private TourneeRepository tourneeRepository;
    @Mock
    private ColisATransporterRepository colisRepository;
    @Mock
    private EvenementPublisher publisher;

    private TransportService service;

    @BeforeEach
    void init() {
        // save() renvoie l'objet recu et donne un identifiant a la tournee, comme le ferait JPA
        lenient().when(tourneeRepository.save(any(Tournee.class))).thenAnswer(inv -> {
            Tournee t = inv.getArgument(0);
            if (t.getId() == null) {
                ReflectionTestUtils.setField(t, "id", 5L);
            }
            return t;
        });
        service = new TransportService(zoneRepository, tourneeRepository, colisRepository, publisher);
    }

    private void zoneEu(boolean bloquee) {
        Zone zone = new Zone("EU");
        if (bloquee) {
            zone.bloquer();
        }
        when(zoneRepository.findById("EU")).thenReturn(Optional.of(zone));
    }

    private List<ColisATransporter> deuxColisEnAttente() {
        return List.of(new ColisATransporter(1L, 11L, 100L, "EU"), new ColisATransporter(2L, 12L, 101L, "EU"));
    }

    // ------------------------------------------------------------ ColisPret

    @Test
    void colisPret_enregistreUnColisEnAttente() {
        when(colisRepository.existsByIdColis(1L)).thenReturn(false);

        service.colisPret(new ColisPret(1L, 11L, 100L, "eu"));

        ArgumentCaptor<ColisATransporter> saved = ArgumentCaptor.forClass(ColisATransporter.class);
        verify(colisRepository).save(saved.capture());
        assertEquals("EU", saved.getValue().getZone());
        assertEquals(StatutColisTransport.EN_ATTENTE, saved.getValue().getStatut());
    }

    @Test
    void colisPret_recuDeuxFois_estIgnore() {
        when(colisRepository.existsByIdColis(1L)).thenReturn(true);

        service.colisPret(new ColisPret(1L, 11L, 100L, "EU"));

        verify(colisRepository, never()).save(any(ColisATransporter.class));
    }

    @Test
    void colisPret_zoneInconnue_estRejete() {
        assertThrows(IllegalArgumentException.class,
                () -> service.colisPret(new ColisPret(1L, 11L, 100L, "XX")));
    }

    // ------------------------------------------------------------ demarrage

    @Test
    void demarrerTournee_embarqueLesColisEnAttenteEtPublie() {
        zoneEu(false);
        when(tourneeRepository.existsByZoneAndStatut("EU", StatutTournee.EN_COURS)).thenReturn(false);
        List<ColisATransporter> colis = deuxColisEnAttente();
        when(colisRepository.findByZoneAndStatutOrderByIdColis("EU", StatutColisTransport.EN_ATTENTE)).thenReturn(colis);

        TourneeDto dto = service.demarrerTournee("eu");

        assertEquals(5L, dto.id());
        assertEquals(StatutTournee.EN_COURS, dto.statut());
        assertEquals(2, dto.colis().size());
        assertTrue(colis.stream().allMatch(c -> c.getStatut() == StatutColisTransport.EN_TOURNEE));
        ArgumentCaptor<TourneeDemarree> evt = ArgumentCaptor.forClass(TourneeDemarree.class);
        verify(publisher).publierTourneeDemarree(evt.capture());
        assertEquals(5L, evt.getValue().tourneeId());
        assertEquals("EU", evt.getValue().zone());
        assertEquals(11L, evt.getValue().colis().get(0).commandeId());
    }

    @Test
    void demarrerTournee_zoneBloquee_estRefuse() {
        zoneEu(true);

        assertThrows(ConflitException.class, () -> service.demarrerTournee("EU"));

        verify(tourneeRepository, never()).save(any(Tournee.class));
        verify(publisher, never()).publierTourneeDemarree(any());
    }

    @Test
    void demarrerTournee_traineauDejaEnTournee_estRefuse() {
        zoneEu(false);
        when(tourneeRepository.existsByZoneAndStatut("EU", StatutTournee.EN_COURS)).thenReturn(true);

        assertThrows(ConflitException.class, () -> service.demarrerTournee("EU"));

        verify(publisher, never()).publierTourneeDemarree(any());
    }

    @Test
    void demarrerTournee_sansColisEnAttente_estRefuse() {
        zoneEu(false);
        when(tourneeRepository.existsByZoneAndStatut("EU", StatutTournee.EN_COURS)).thenReturn(false);
        when(colisRepository.findByZoneAndStatutOrderByIdColis("EU", StatutColisTransport.EN_ATTENTE))
                .thenReturn(List.of());

        assertThrows(ConflitException.class, () -> service.demarrerTournee("EU"));

        verify(publisher, never()).publierTourneeDemarree(any());
    }

    @Test
    void demarrerTournee_zoneInconnue_donneUneErreur404() {
        when(zoneRepository.findById("XX")).thenReturn(Optional.empty());

        assertThrows(IntrouvableException.class, () -> service.demarrerTournee("XX"));
    }

    // ------------------------------------------------------------ fin de tournee

    @Test
    void terminerTournee_livreLesColisEtPublie() {
        Tournee tournee = new Tournee("EU", LocalDateTime.now());
        ReflectionTestUtils.setField(tournee, "id", 5L);
        when(tourneeRepository.findById(5L)).thenReturn(Optional.of(tournee));
        List<ColisATransporter> colis = deuxColisEnAttente();
        colis.forEach(c -> c.embarquer(5L));
        when(colisRepository.findByIdTourneeOrderByIdColis(5L)).thenReturn(colis);

        TourneeDto dto = service.terminerTournee(5L);

        assertEquals(StatutTournee.TERMINEE, dto.statut());
        assertTrue(colis.stream().allMatch(c -> c.getStatut() == StatutColisTransport.LIVRE));
        ArgumentCaptor<TourneeTerminee> evt = ArgumentCaptor.forClass(TourneeTerminee.class);
        verify(publisher).publierTourneeTerminee(evt.capture());
        assertEquals(2, evt.getValue().colis().size());
    }

    @Test
    void terminerTournee_dejaTerminee_estRefuse() {
        Tournee tournee = new Tournee("EU", LocalDateTime.now());
        tournee.terminer(LocalDateTime.now());
        when(tourneeRepository.findById(5L)).thenReturn(Optional.of(tournee));

        assertThrows(ConflitException.class, () -> service.terminerTournee(5L));

        verify(publisher, never()).publierTourneeTerminee(any());
    }

    @Test
    void terminerTournee_inconnue_donneUneErreur404() {
        when(tourneeRepository.findById(9L)).thenReturn(Optional.empty());

        assertThrows(IntrouvableException.class, () -> service.terminerTournee(9L));
    }

    // ------------------------------------------------------------ zones

    @Test
    void bloquerZone_publieZoneBloquee() {
        zoneEu(false);

        assertTrue(service.bloquerZone("EU").bloquee());

        verify(publisher).publierZoneBloquee(new ZoneBloquee("EU"));
    }

    @Test
    void bloquerZone_dejaBloquee_nePublieRien() {
        zoneEu(true);

        assertTrue(service.bloquerZone("EU").bloquee());

        verify(publisher, never()).publierZoneBloquee(any());
    }

    @Test
    void debloquerZone_publieZoneDebloquee() {
        zoneEu(true);

        assertFalse(service.debloquerZone("EU").bloquee());

        verify(publisher).publierZoneDebloquee(new ZoneDebloquee("EU"));
    }

    @Test
    void debloquerZone_nonBloquee_nePublieRien() {
        zoneEu(false);

        service.debloquerZone("EU");

        verify(publisher, never()).publierZoneDebloquee(any());
    }
}
