package com.example.statistiques.web;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

import com.example.statistiques.model.StatistiquesService;

@RestController
@RequestMapping("/stats")
public class StatistiquesController {
    private final StatistiquesService service;

    public StatistiquesController(StatistiquesService service) {
        this.service = service;
    }

    /** Ex : GET /stats/produits/PC */
    @GetMapping("/produits/{produit}")
    public Map<String, Object> produit(@PathVariable String produit) {
        return Map.of("produit", produit, "nb_commandes", service.nbCommandes(produit));
    }

    /** Ex : GET /stats/ca/2026-11 */
    @GetMapping("/ca/{mois}")
    public Map<String, Object> ca(@PathVariable String mois) {
        return Map.of("mois", mois, "chiffre_affaires", service.chiffreAffaires(mois));
    }

    @GetMapping
    public Map<String, Object> tout() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("commandes_par_produit", service.produits());
        m.put("ca_par_mois", service.mois());
        return m;
    }
}
