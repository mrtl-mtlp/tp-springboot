package com.example.clients.model;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class CommandeConsumer {
    private static final Logger log = LoggerFactory.getLogger(CommandeConsumer.class);
    private final ClientService service;

    public CommandeConsumer(ClientService service) {
        this.service = service;
    }

    @KafkaListener(topics = "${app.topic}")
    public void consommer(ConsumerRecord<String, CommandeEvent> record) {
        CommandeEvent e = record.value();
        int total = service.incrementer(e.clientId());
        log.info("[CLIENTS] (partition={}, offset={}) Client #{} {} | produit={} | montant={} EUR",
                record.partition(), record.offset(), e.clientId(), service.nom(e.clientId()),
                e.produit(), e.montant());
        log.info("[CLIENTS] Total commandes du client #{} = {}", e.clientId(), total);
        log.info("[CLIENTS] Recapitulatif : {}", service.stats());
    }
}
