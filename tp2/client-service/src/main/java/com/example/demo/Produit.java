package com.example.demo;

public class Produit {

    private int id;
    private String nom;
    private double prix;

    public Produit(int id, String nom, double prix) {
        this.id = id;
        this.nom = nom;
        this.prix = prix;

    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNom(String n) {
        this.nom = n;
    }

    public void setPrix(double p) {
        this.prix = p;
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public double getPrix() {
        return prix;
    }

}