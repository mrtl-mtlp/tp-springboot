package com.example.commandes.web;

import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.commandes.model.CommandeEvent;
import com.example.commandes.model.CommandeProducer;
import com.example.commandes.model.CommandeRequest;

@RestController
@RequestMapping("/commandes")
public class CommandeController {

    private final CommandeProducer producer;
    private final AtomicLong sequence = new AtomicLong(0);

    public CommandeController(CommandeProducer producer) {
        this.producer = producer;
    }

    @PostMapping
    public ResponseEntity<CommandeEvent> creer(@RequestBody CommandeRequest req) {
        if (req.clientId() == null || req.produit() == null || req.produit().isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String date = (req.date() == null || req.date().isBlank()) ? LocalDate.now().toString() : req.date();
        CommandeEvent event = new CommandeEvent(sequence.incrementAndGet(), req.clientId(),
                req.produit(), req.montant(), date);
        producer.publier(event);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(event);
    }
}
