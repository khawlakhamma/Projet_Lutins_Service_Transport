package org.example.projet_lutins_service_transport.messaging;

import org.example.projet_lutins_service_transport.service.TransportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Point d'entree des messages : aiguille chaque message selon sa routing key. */
@Component
public class TransportListener {

    private static final Logger log = LoggerFactory.getLogger(TransportListener.class);

    private final TransportService transportService;

    public TransportListener(TransportService transportService) {
        this.transportService = transportService;
    }

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void recevoir(Message message) {
        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        byte[] corps = message.getBody();
        log.info("Message recu : {}", routingKey);
        try {
            switch (routingKey) {
                case RabbitConfig.RK_COLIS_PRET ->
                        transportService.colisPret(Json.lire(corps, ColisPret.class));
                default -> log.warn("Routing key inattendue, message ignore : {}", routingKey);
            }
        } catch (RuntimeException e) {
            // message illisible ou incoherent : on ne le rejoue pas indefiniment
            log.error("Message {} rejete : {}", routingKey, e.getMessage());
            throw new AmqpRejectAndDontRequeueException("Message " + routingKey + " rejete", e);
        }
    }
}
