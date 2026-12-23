package com.example.carrental.model;


/**
 * Critères de recherche / filtrage du catalogue.
 * (Le diagramme prévoyait un simple String ; cet objet permet de combiner plusieurs filtres.)
 */
public class CriteresRecherche {
    private String texte = "";
    private int categorieId = 0;          // 0 = toutes les catégories
    private Carburant carburant;          // null = tous
    private Boite boite;                  // null = toutes
    private StatutVoiture statut;         // null = tous
    private double prixMax = 0;           // 0 = pas de limite
    private int nbPlacesMin = 0;          // 0 = pas de minimum

    public String getTexte() {
        return texte;
    }

    public void setTexte(String texte) {
        this.texte = texte == null ? "" : texte;
    }

    public int getCategorieId() {
        return categorieId;
    }

    public void setCategorieId(int categorieId) {
        this.categorieId = categorieId;
    }

    public Carburant getCarburant() {
        return carburant;
    }

    public void setCarburant(Carburant carburant) {
        this.carburant = carburant;
    }

    public Boite getBoite() {
        return boite;
    }

    public void setBoite(Boite boite) {
        this.boite = boite;
    }

    public StatutVoiture getStatut() {
        return statut;
    }

    public void setStatut(StatutVoiture statut) {
        this.statut = statut;
    }

    public double getPrixMax() {
        return prixMax;
    }

    public void setPrixMax(double prixMax) {
        this.prixMax = prixMax;
    }

    public int getNbPlacesMin() {
        return nbPlacesMin;
    }

    public void setNbPlacesMin(int nbPlacesMin) {
        this.nbPlacesMin = nbPlacesMin;
    }

    public boolean isDisponiblesSeulement() {
        return statut == StatutVoiture.DISPONIBLE;
    }

    public void setDisponiblesSeulement(boolean disponiblesSeulement) {
        this.statut = disponiblesSeulement ? StatutVoiture.DISPONIBLE : null;
    }

    public void reinitialiser() {
        texte = "";
        categorieId = 0;
        carburant = null;
        boite = null;
        statut = null;
        prixMax = 0;
        nbPlacesMin = 0;
    }

    public CriteresRecherche copie() {
        CriteresRecherche c = new CriteresRecherche();
        c.texte = texte;
        c.categorieId = categorieId;
        c.carburant = carburant;
        c.boite = boite;
        c.statut = statut;
        c.prixMax = prixMax;
        c.nbPlacesMin = nbPlacesMin;
        return c;
    }
}