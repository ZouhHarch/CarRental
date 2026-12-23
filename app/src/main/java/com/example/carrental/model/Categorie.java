package com.example.carrental.model;


import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Categorie {
    private int id;
    private String libelle;
    /** Voitures de la catégorie (non chargées automatiquement : à remplir au besoin). */
    private List<Voiture> voitures = new ArrayList<>();

    public Categorie() {
    }

    public Categorie(int id, String libelle) {
        this.id = id;
        this.libelle = libelle;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public List<Voiture> getVoitures() {
        return voitures;
    }

    public void setVoitures(List<Voiture> voitures) {
        this.voitures = voitures == null ? new ArrayList<>() : voitures;
    }

    /** Utilisé par les Spinner et les ListView pour afficher le libellé. */
    @Override
    public String toString() {
        return libelle;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categorie)) return false;
        Categorie that = (Categorie) o;
        return id == that.id && Objects.equals(libelle, that.libelle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, libelle);
    }
}