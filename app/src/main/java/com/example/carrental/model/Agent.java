package com.example.carrental.model;

public class Agent extends Utilisateur {
    private String matricule;

    @Override public String getRole() { return "AGENT"; }
    public String getMatricule() { return matricule; }
    public void setMatricule(String m) { matricule = m; }
}