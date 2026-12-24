package com.example.carrental.model;

public class Statistiques {
    private int nbTotalReservations;
    private int nbEnAttente;
    private int nbVoituresDisponibles;
    private int nbClients;
    private double tauxOccupation;      // en pourcentage
    private String voitureLaPlusLouee;

    public int getNbTotalReservations() { return nbTotalReservations; }
    public void setNbTotalReservations(int v) { this.nbTotalReservations = v; }
    public int getNbEnAttente() { return nbEnAttente; }
    public void setNbEnAttente(int v) { this.nbEnAttente = v; }
    public int getNbVoituresDisponibles() { return nbVoituresDisponibles; }
    public void setNbVoituresDisponibles(int v) { this.nbVoituresDisponibles = v; }
    public int getNbClients() { return nbClients; }
    public void setNbClients(int v) { this.nbClients = v; }
    public double getTauxOccupation() { return tauxOccupation; }
    public void setTauxOccupation(double v) { this.tauxOccupation = v; }
    public String getVoitureLaPlusLouee() { return voitureLaPlusLouee; }
    public void setVoitureLaPlusLouee(String v) { this.voitureLaPlusLouee = v; }
}
