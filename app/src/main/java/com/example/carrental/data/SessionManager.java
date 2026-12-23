package com.example.carrental.data;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.carrental.model.Utilisateur;

public class SessionManager {
    private final SharedPreferences prefs;

    public SessionManager(Context c) {
        prefs = c.getApplicationContext().getSharedPreferences("session", Context.MODE_PRIVATE);
    }
    public void sauvegarder(Utilisateur u) {
        prefs.edit().putString("email", u.getEmail()).putString("role", u.getRole()).apply();
    }
    public String getEmail() { return prefs.getString("email", null); }
    public String getRole() { return prefs.getString("role", null); }
    public void effacer() { prefs.edit().clear().apply(); }
}