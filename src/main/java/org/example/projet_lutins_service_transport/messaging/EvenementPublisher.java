package org.example.projet_lutins_service_transport.messaging;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.UUID;

/** Publie les evenements du service Transport sur l'exchange noel.events. */
@Component
public class EvenementPublisher {

    private final RabbitTemplate rabbitTemplate;

    public EvenementPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publierTourneeDemarree(TourneeDemarree message) {
        publier(RabbitConfig.RK_TOURNEE_DEMARREE, "TourneeDemarree", String.valueOf(message.tourneeId()), message);
    }

    public void publierTourneeTerminee(TourneeTerminee message) {
        publier(RabbitConfig.RK_TOURNEE_TERMINEE, "TourneeTerminee", String.valueOf(message.tourneeId()), message);
    }

    public void publierZoneBloquee(ZoneBloquee message) {
        publier(RabbitConfig.RK_ZONE_BLOQUEE, "ZoneBloquee", message.zone(), message);
    }

    public void publierZoneDebloquee(ZoneDebloquee message) {
        publier(RabbitConfig.RK_ZONE_DEBLOQUEE, "ZoneDebloquee", message.zone(), message);
    }

    private void publier(String routingKey, String type, String correlationId, Object contenu) {
        Message message = MessageBuilder.withBody(Json.ecrire(contenu))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding("UTF-8")
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .setMessageId(UUID.randomUUID().toString())
                .setCorrelationId(correlationId)
                .setType(type)
                .setTimestamp(new Date())
                .build();
        rabbitTemplate.send(RabbitConfig.EXCHANGE, routingKey, message);
    }
}
