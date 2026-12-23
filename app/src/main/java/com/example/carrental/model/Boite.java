package com.example.carrental.model;


public enum Boite {
    MANUELLE("Manuelle"),
    AUTOMATIQUE("Automatique");

    private final String libelle;

    Boite(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }

    public static Boite fromString(String valeur) {
        if (valeur != null) {
            for (Boite b : values()) {
                if (b.name().equals(valeur)) return b;
            }
        }
        return MANUELLE;
    }
}
