package com.example.demo.web;

import java.util.List;
import java.util.Arrays;
import com.example.demo.Produit;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/produits")
public class ProduitController {

    private List<Produit> produits = Arrays.asList(
            new Produit(1, "Ordinateur", 1200),
            new Produit(2, "Telephone", 800),
            new Produit(3, "Tablette", 500));

    @GetMapping("/{id}")
    public Produit getProduit(@PathVariable Long id) {
        return produits.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }
}