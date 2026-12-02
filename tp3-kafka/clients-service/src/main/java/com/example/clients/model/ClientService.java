package com.example.clients.model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Service;

@Service
public class ClientService {
    /** Base de clients simulee en memoire. */
    private final Map<Long, String> clients = Map.of(1L, "Alice Martin", 2L, "Bob Durand", 3L, "Chloe Bernard");
    private final Map<Long, AtomicInteger> nbCommandes = new ConcurrentHashMap<>();

    public String nom(Long id) {
        return clients.getOrDefault(id, "Client inconnu #" + id);
    }

    public int incrementer(Long id) {
        return nbCommandes.computeIfAbsent(id, k -> new AtomicInteger()).incrementAndGet();
    }

    public Map<Long, AtomicInteger> stats() {
        return nbCommandes;
    }
}
