package com.example.statistiques.model;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StatistiquesConsumer {
    private static final Logger log = LoggerFactory.getLogger(StatistiquesConsumer.class);
    private final StatistiquesService service;

    public StatistiquesConsumer(StatistiquesService service) {
        this.service = service;
    }

    @KafkaListener(topics = "${app.topic}")
    public void consommer(ConsumerRecord<String, CommandeEvent> record) {
        CommandeEvent e = record.value();
        service.enregistrer(e);
        String mois = (e.date() != null && e.date().length() >= 7) ? e.date().substring(0, 7) : "inconnu";
        log.info("[STATS] (partition={}, offset={}) commande {} | produit={} -> {} commande(s) | CA {} = {} EUR",
                record.partition(), record.offset(), e.commandeId(), e.produit(),
                service.nbCommandes(e.produit()), mois, service.chiffreAffaires(mois));
    }
}
