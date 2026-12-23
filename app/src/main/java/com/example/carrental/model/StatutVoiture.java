package com.example.carrental.model;


public enum StatutVoiture {
    DISPONIBLE("Disponible"),
    LOUE("Loué"),
    EN_MAINTENANCE("En maintenance");

    private final String libelle;

    StatutVoiture(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }

    /** Convertit le nom stocké en base (ex: "LOUE") en enum. Valeur par défaut : DISPONIBLE. */
    public static StatutVoiture fromString(String valeur) {
        if (valeur != null) {
            for (StatutVoiture s : values()) {
                if (s.name().equals(valeur)) return s;
            }
        }
        return DISPONIBLE;
    }
}