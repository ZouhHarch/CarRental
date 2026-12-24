package com.example.carrental.model;

import java.util.Date;

public class Reservation {
    private int id;
    private int idClient;      // clé étrangère vers Utilisateur
    private int idVoiture;     // clé étrangère vers Voiture
    private Date dateDebut;
    private Date dateFin;
    private double prixTotal;
    private Date dateCreation;
    private StatutReservation statut;

    // Champs d'affichage, remplis par le DAO grâce à une jointure (non stockés)
    private String libelleVoiture;
    private String nomClient;

    public Reservation() { }

    // ---------- Logique métier ----------

    /** Nombre de jours de location (minimum 1). Le jour de retour n'est pas compté. */
    public int calculerDuree() {
        long diff = dateFin.getTime() - dateDebut.getTime();
        return (int) Math.max(1, Math.round(diff / 86400000.0));
    }

    public double calculerPrixTotal(double prixParJour) {
        return calculerDuree() * prixParJour;
    }

    public void confirmer() {
        exiger(statut == StatutReservation.EN_ATTENTE, "Seule une réservation en attente peut être confirmée.");
        statut = StatutReservation.CONFIRMEE;
    }

    public void refuser() {
        exiger(statut == StatutReservation.EN_ATTENTE, "Seule une réservation en attente peut être refusée.");
        statut = StatutReservation.ANNULEE;
    }

    public void demarrer() {
        exiger(statut == StatutReservation.CONFIRMEE, "Le départ n'est possible que pour une réservation confirmée.");
        statut = StatutReservation.EN_COURS;
    }

    public void terminer() {
        exiger(statut == StatutReservation.EN_COURS, "Le retour n'est possible que pour une location en cours.");
        statut = StatutReservation.TERMINEE;
    }

    public void annuler() {
        exiger(statut == StatutReservation.EN_ATTENTE || statut == StatutReservation.CONFIRMEE,
                "Cette réservation ne peut plus être annulée.");
        statut = StatutReservation.ANNULEE;
    }

    private void exiger(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    // ---------- Getters / setters ----------
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdClient() { return idClient; }
    public void setIdClient(int idClient) { this.idClient = idClient; }
    public int getIdVoiture() { return idVoiture; }
    public void setIdVoiture(int idVoiture) { this.idVoiture = idVoiture; }
    public Date getDateDebut() { return dateDebut; }
    public void setDateDebut(Date dateDebut) { this.dateDebut = dateDebut; }
    public Date getDateFin() { return dateFin; }
    public void setDateFin(Date dateFin) { this.dateFin = dateFin; }
    public double getPrixTotal() { return prixTotal; }
    public void setPrixTotal(double prixTotal) { this.prixTotal = prixTotal; }
    public Date getDateCreation() { return dateCreation; }
    public void setDateCreation(Date dateCreation) { this.dateCreation = dateCreation; }
    public StatutReservation getStatut() { return statut; }
    public void setStatut(StatutReservation statut) { this.statut = statut; }
    public String getLibelleVoiture() { return libelleVoiture; }
    public void setLibelleVoiture(String libelleVoiture) { this.libelleVoiture = libelleVoiture; }
    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }
}

