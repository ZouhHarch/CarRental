package com.example.carrental.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Statistiques {
    private int nbTotalReservations;
    private int nbEnAttente;
    private int nbVoituresDisponibles;
    private int nbVoituresTotal;
    private int nbVoituresLouees;
    private int nbClients;
    private double tauxOccupation;      // en pourcentage
    private double revenuEstime;        // somme des prix des réservations non annulées
    private String voitureLaPlusLouee;

    // Nombre de réservations par statut (ordre conservé)
    private final Map<StatutReservation, Integer> parStatut = new LinkedHashMap<>();
    // Réservations créées par mois (6 derniers mois)
    private final List<String> moisLabels = new ArrayList<>();
    private final List<Integer> moisValeurs = new ArrayList<>();
    // Top des voitures les plus louées
    private final List<String> topVoitures = new ArrayList<>();
    private final List<Integer> topVoituresNb = new ArrayList<>();

    public int getNbTotalReservations() { return nbTotalReservations; }
    public void setNbTotalReservations(int v) { this.nbTotalReservations = v; }
    public int getNbEnAttente() { return nbEnAttente; }
    public void setNbEnAttente(int v) { this.nbEnAttente = v; }
    public int getNbVoituresDisponibles() { return nbVoituresDisponibles; }
    public void setNbVoituresDisponibles(int v) { this.nbVoituresDisponibles = v; }
    public int getNbVoituresTotal() { return nbVoituresTotal; }
    public void setNbVoituresTotal(int v) { this.nbVoituresTotal = v; }
    public int getNbVoituresLouees() { return nbVoituresLouees; }
    public void setNbVoituresLouees(int v) { this.nbVoituresLouees = v; }
    public int getNbClients() { return nbClients; }
    public void setNbClients(int v) { this.nbClients = v; }
    public double getTauxOccupation() { return tauxOccupation; }
    public void setTauxOccupation(double v) { this.tauxOccupation = v; }
    public double getRevenuEstime() { return revenuEstime; }
    public void setRevenuEstime(double v) { this.revenuEstime = v; }
    public String getVoitureLaPlusLouee() { return voitureLaPlusLouee; }
    public void setVoitureLaPlusLouee(String v) { this.voitureLaPlusLouee = v; }

    public Map<StatutReservation, Integer> getParStatut() { return parStatut; }
    public void putStatut(StatutReservation statut, int nombre) { parStatut.put(statut, nombre); }

    public List<String> getMoisLabels() { return moisLabels; }
    public List<Integer> getMoisValeurs() { return moisValeurs; }
    public void addMois(String label, int valeur) { moisLabels.add(label); moisValeurs.add(valeur); }

    public List<String> getTopVoitures() { return topVoitures; }
    public List<Integer> getTopVoituresNb() { return topVoituresNb; }
    public void addTop(String nom, int nombre) { topVoitures.add(nom); topVoituresNb.add(nombre); }
}