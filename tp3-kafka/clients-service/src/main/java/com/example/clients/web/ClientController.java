package com.example.clients.web;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.web.bind.annotation.*;

import com.example.clients.model.ClientService;

@RestController
@RequestMapping("/clients")
public class ClientController {
    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @GetMapping("/stats")
    public Map<Long, AtomicInteger> stats() {
        return service.stats();
    }

    @GetMapping("/{id}/commandes")
    public Map<String, Object> commandes(@PathVariable Long id) {
        AtomicInteger n = service.stats().get(id);
        return Map.of("client_id", id, "nom", service.nom(id), "nb_commandes", n == null ? 0 : n.get());
    }
}
