package com.example.carrental.model;


public enum Carburant {
    ESSENCE("Essence"),
    DIESEL("Diesel"),
    HYBRIDE("Hybride"),
    ELECTRIQUE("Électrique");

    private final String libelle;

    Carburant(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }

    public static Carburant fromString(String valeur) {
        if (valeur != null) {
            for (Carburant c : values()) {
                if (c.name().equals(valeur)) return c;
            }
        }
        return ESSENCE;
    }
}
