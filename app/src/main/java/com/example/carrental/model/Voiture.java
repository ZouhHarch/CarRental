package com.example.carrental.model;


import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class Voiture {
    private int id;
    private String marque;
    private String modele;
    private int annee;
    private String immatriculation;
    private int nbPlaces;
    private double prixParJour;
    private List<String> photos = new ArrayList<>();
    private Carburant carburant = Carburant.ESSENCE;
    private Boite boite = Boite.MANUELLE;
    private StatutVoiture statut = StatutVoiture.DISPONIBLE;
    private Categorie categorie;

    public Voiture() {
    }

    // ---------- Méthodes métier (diagramme de classes) ----------

    /**
     * Une voiture est disponible si son statut est DISPONIBLE et si la période demandée est valide.
     * La vérification des chevauchements avec d'autres réservations est faite par le module
     * Réservation (ReservationDao) du Membre 3.
     */
    public boolean estDisponible(Date dateDebut, Date dateFin) {
        if (statut != StatutVoiture.DISPONIBLE) return false;
        if (dateDebut == null || dateFin == null) return true;
        return !dateFin.before(dateDebut);
    }

    public double calculerPrix(int nbJours) {
        return nbJours <= 0 ? 0 : prixParJour * nbJours;
    }

    public void changerStatut(StatutVoiture nouveauStatut) {
        if (nouveauStatut != null) {
            this.statut = nouveauStatut;
        }
    }

    // ---------- Utilitaires ----------

    public String getTitre() {
        return (marque == null ? "" : marque) + " " + (modele == null ? "" : modele);
    }

    public String getPremierePhoto() {
        return photos.isEmpty() ? null : photos.get(0);
    }

    // ---------- Getters / Setters ----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public String getModele() {
        return modele;
    }

    public void setModele(String modele) {
        this.modele = modele;
    }

    public int getAnnee() {
        return annee;
    }

    public void setAnnee(int annee) {
        this.annee = annee;
    }

    public String getImmatriculation() {
        return immatriculation;
    }

    public void setImmatriculation(String immatriculation) {
        this.immatriculation = immatriculation;
    }

    public int getNbPlaces() {
        return nbPlaces;
    }

    public void setNbPlaces(int nbPlaces) {
        this.nbPlaces = nbPlaces;
    }

    public double getPrixParJour() {
        return prixParJour;
    }

    public void setPrixParJour(double prixParJour) {
        this.prixParJour = prixParJour;
    }

    public List<String> getPhotos() {
        return photos;
    }

    public void setPhotos(List<String> photos) {
        this.photos = photos == null ? new ArrayList<>() : photos;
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

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Voiture)) return false;
        Voiture v = (Voiture) o;
        return id == v.id
                && annee == v.annee
                && nbPlaces == v.nbPlaces
                && Double.compare(prixParJour, v.prixParJour) == 0
                && Objects.equals(marque, v.marque)
                && Objects.equals(modele, v.modele)
                && Objects.equals(immatriculation, v.immatriculation)
                && Objects.equals(photos, v.photos)
                && carburant == v.carburant
                && boite == v.boite
                && statut == v.statut
                && Objects.equals(categorie, v.categorie);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, marque, modele, annee, immatriculation, nbPlaces, prixParJour,
                photos, carburant, boite, statut, categorie);
    }
}
