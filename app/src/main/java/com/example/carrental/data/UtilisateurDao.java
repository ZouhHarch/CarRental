package com.example.carrental.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import com.example.carrental.model.*;
import java.util.*;

public class UtilisateurDao implements IUtilisateurDao {
    private final DatabaseHelper helper;

    public UtilisateurDao(Context c) { helper = DatabaseHelper.getInstance(c); }

    @Override public long inserer(Utilisateur u) {
        ContentValues cv = valeurs(u);
        cv.put("mot_de_passe", u.getMotDePasse());
        cv.put("role", u.getRole());
        return helper.getWritableDatabase().insert("utilisateur", null, cv); // -1 si échec
    }

    @Override
    public int modifier(Utilisateur u) {
        ContentValues cv = valeurs(u);
        cv.put("mot_de_passe", u.getMotDePasse()); // toujours le hash
        return helper.getWritableDatabase().update("utilisateur", cv,
                "id=?", new String[]{String.valueOf(u.getId())});
    }

    @Override public int supprimer(int id) {
        return helper.getWritableDatabase().delete("utilisateur",
                "id=?", new String[]{String.valueOf(id)});
    }

    @Override public Utilisateur trouverParEmail(String email) {
        List<Utilisateur> l = chercher("email=?", email);
        return l.isEmpty() ? null : l.get(0);
    }

    @Override public List<Client> getClients() {
        List<Client> r = new ArrayList<>();
        for (Utilisateur u : chercher("role=?", "CLIENT")) r.add((Client) u);
        return r;
    }

    @Override public List<Agent> getAgents() {
        List<Agent> r = new ArrayList<>();
        for (Utilisateur u : chercher("role=?", "AGENT")) r.add((Agent) u);
        return r;
    }

    private ContentValues valeurs(Utilisateur u) {
        ContentValues cv = new ContentValues();
        cv.put("nom", u.getNom());
        cv.put("prenom", u.getPrenom());
        cv.put("email", u.getEmail());
        cv.put("telephone", u.getTelephone());
        if (u instanceof Client) {
            Client c = (Client) u;
            cv.put("numero_permis", c.getNumeroPermis());
            if (c.getDateNaissance() != null)
                cv.put("date_naissance", c.getDateNaissance().getTime());
        } else if (u instanceof Agent) {
            cv.put("matricule", ((Agent) u).getMatricule());
        }
        return cv;
    }

    private List<Utilisateur> chercher(String where, String arg) {
        List<Utilisateur> liste = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().query("utilisateur", null, where,
                new String[]{arg}, null, null, "nom")) {
            while (c.moveToNext()) liste.add(lire(c));
        }
        return liste;
    }

    private Utilisateur lire(Cursor c) {
        String role = texte(c, "role");
        Utilisateur u;
        if (role.equals("CLIENT")) {
            Client cl = new Client();
            cl.setNumeroPermis(texte(c, "numero_permis"));
            int i = c.getColumnIndexOrThrow("date_naissance");
            if (!c.isNull(i)) cl.setDateNaissance(new Date(c.getLong(i)));
            u = cl;
        } else {
            Agent a = role.equals("ADMIN") ? new Administrateur() : new Agent();
            a.setMatricule(texte(c, "matricule"));
            u = a;
        }
        u.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        u.setNom(texte(c, "nom"));
        u.setPrenom(texte(c, "prenom"));
        u.setEmail(texte(c, "email"));
        u.setTelephone(texte(c, "telephone"));
        u.setMotDePasse(texte(c, "mot_de_passe"));
        return u;
    }

    private String texte(Cursor c, String col) {
        return c.getString(c.getColumnIndexOrThrow(col));
    }
}