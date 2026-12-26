package org.example.projet_lutins_service_transport.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Topologie RabbitMQ du service Transport : un exchange commun, une file propre au service. */
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "noel.events";
    public static final String QUEUE = "q.transport";

    // Message consomme
    public static final String RK_COLIS_PRET = "logistique.colis.pret";

    // Messages publies
    public static final String RK_TOURNEE_DEMARREE = "transport.tournee.demarree";
    public static final String RK_TOURNEE_TERMINEE = "transport.tournee.terminee";
    public static final String RK_ZONE_BLOQUEE = "transport.zone.bloquee";
    public static final String RK_ZONE_DEBLOQUEE = "transport.zone.debloquee";

    @Bean
    public TopicExchange noelEvents() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue queueTransport() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding bindingColisPret(Queue queueTransport, TopicExchange noelEvents) {
        return BindingBuilder.bind(queueTransport).to(noelEvents).with(RK_COLIS_PRET);
    }
}
