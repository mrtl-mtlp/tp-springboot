package com.example.statistiques.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CommandeEvent(
        @JsonProperty("commande_id") Long commandeId,
        @JsonProperty("client_id") Long clientId,
        @JsonProperty("produit") String produit,
        @JsonProperty("montant") double montant,
        @JsonProperty("date") String date) {
}
