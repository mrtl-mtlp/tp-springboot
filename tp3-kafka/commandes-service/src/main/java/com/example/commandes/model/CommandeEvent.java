package com.example.commandes.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Evenement publie dans le topic "commandes-creees". date = yyyy-MM-dd 
 * représente les données transmises aux autres microservices via Kafka
*/
public record CommandeEvent(
        @JsonProperty("commande_id") Long commandeId,
        @JsonProperty("client_id") Long clientId,
        @JsonProperty("produit") String produit,
        @JsonProperty("montant") double montant,
        @JsonProperty("date") String date) {
}
