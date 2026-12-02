package com.example.commandes.model;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class CommandeProducer {
    private static final Logger log = LoggerFactory.getLogger(CommandeProducer.class);

    private final KafkaTemplate<String, CommandeEvent> kafkaTemplate;
    private final String topic;

    public CommandeProducer(KafkaTemplate<String, CommandeEvent> kafkaTemplate, @Value("${app.topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publier(CommandeEvent event) {
        // cle = client_id : toutes les commandes d'un client vont dans la meme partition (ordre de publication respecté)
        kafkaTemplate.send(topic, String.valueOf(event.clientId()), event)
                .whenComplete((res, ex) -> {
                    if (ex != null) {
                        log.error("Echec d'envoi de la commande {}", event.commandeId(), ex);
                    } else {
                        log.info("[PRODUCER] commande {} publiee -> topic={} partition={} offset={}",
                                event.commandeId(), res.getRecordMetadata().topic(),
                                res.getRecordMetadata().partition(), res.getRecordMetadata().offset());
                    }
                });
    }
}
