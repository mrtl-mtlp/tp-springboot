package com.example.demo.web;


import com.example.demo.Produit;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@RestController
@RequestMapping("/client")
public class ClientProduitController {

    private final RestTemplate restTemplate;

    public ClientProduitController(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @GetMapping("/produit/{id}")
    public Produit getProduit(@PathVariable int id) {

        String url = "http://localhost:8080/produits/" + id;

        return restTemplate.getForObject(url, Produit.class);
    }
}