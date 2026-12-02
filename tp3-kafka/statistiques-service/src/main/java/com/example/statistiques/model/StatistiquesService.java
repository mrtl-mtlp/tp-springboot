package com.example.statistiques.model;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.DoubleAdder;
import org.springframework.stereotype.Service;

@Service
public class StatistiquesService {
    private final Map<String, AtomicInteger> parProduit = new ConcurrentHashMap<>();
    private final Map<String, DoubleAdder> caParMois = new ConcurrentHashMap<>();

    public void enregistrer(CommandeEvent e) {
        parProduit.computeIfAbsent(e.produit(), k -> new AtomicInteger()).incrementAndGet();
        String mois = (e.date() != null && e.date().length() >= 7) ? e.date().substring(0, 7) : "inconnu";
        caParMois.computeIfAbsent(mois, k -> new DoubleAdder()).add(e.montant());
    }

    public int nbCommandes(String produit) {
        AtomicInteger n = parProduit.get(produit);
        return n == null ? 0 : n.get();
    }

    public double chiffreAffaires(String mois) {
        DoubleAdder a = caParMois.get(mois);
        return a == null ? 0 : a.sum();
    }

    public Map<String, AtomicInteger> produits() {
        return parProduit;
    }

    public Map<String, DoubleAdder> mois() {
        return caParMois;
    }
}
