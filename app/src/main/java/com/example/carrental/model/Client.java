package com.example.carrental.model;

import java.util.Date;

public class Client extends Utilisateur {
    private String numeroPermis;
    private Date dateNaissance;

    @Override public String getRole() { return "CLIENT"; }
    public String getNumeroPermis() { return numeroPermis; }
    public void setNumeroPermis(String n) { numeroPermis = n; }
    public Date getDateNaissance() { return dateNaissance; }
    public void setDateNaissance(Date d) { dateNaissance = d; }
}