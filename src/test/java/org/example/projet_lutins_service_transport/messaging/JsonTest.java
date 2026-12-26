package org.example.projet_lutins_service_transport.messaging;

import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonTest {

    @Test
    void lireColisPretRecu_ignoreLesChampsInconnus() {
        String json = "{\"colisId\":4,\"commandeId\":7,\"enfantId\":3,\"zone\":\"EU\",\"champInconnu\":\"x\"}";

        ColisPret message = Json.lire(json.getBytes(StandardCharsets.UTF_8), ColisPret.class);

        assertEquals(4L, message.colisId());
        assertEquals(7L, message.commandeId());
        assertEquals("EU", message.zone());
    }

    @Test
    void ecrireTourneeDemarree_puisLaRelire() {
        TourneeDemarree message = new TourneeDemarree(2L, "EU", List.of(new ColisRef(4L, 7L)));

        TourneeDemarree relu = Json.lire(Json.ecrire(message), TourneeDemarree.class);

        assertEquals(message, relu);
    }
}
