package com.example.commandes.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Récupère du JSON et transforme en objet CommandeRequest */
public record CommandeRequest(
        @JsonProperty("client_id") Long clientId,
        @JsonProperty("produit") String produit,
        @JsonProperty("montant") double montant,
        @JsonProperty("date") String date) {
}
