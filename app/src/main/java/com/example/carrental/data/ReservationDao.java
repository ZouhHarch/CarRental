package com.example.carrental.data;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.example.carrental.model.Reservation;
import com.example.carrental.model.StatutReservation;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ReservationDao implements IReservationDao {

    private static final String SELECT =
            "SELECT r.*, (v.marque || ' ' || v.modele) AS libelle_voiture, "
                    + "(u.prenom || ' ' || u.nom) AS nom_client "
                    + "FROM reservation r "
                    + "LEFT JOIN voiture v ON v.id = r.id_voiture "
                    + "LEFT JOIN utilisateur u ON u.id = r.id_client ";

    private final DatabaseHelper helper;

    public ReservationDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public long inserer(Reservation r) {
        ContentValues v = new ContentValues();
        v.put("id_client", r.getIdClient());
        v.put("id_voiture", r.getIdVoiture());
        v.put("date_debut", r.getDateDebut().getTime());
        v.put("date_fin", r.getDateFin().getTime());
        v.put("prix_total", r.getPrixTotal());
        v.put("date_creation", r.getDateCreation().getTime());
        v.put("statut", r.getStatut().name());
        return helper.getWritableDatabase().insert("reservation", null, v);
    }

    @Override
    public List<Reservation> getTout() {
        return lister("ORDER BY r.date_creation DESC", null);
    }

    @Override
    public List<Reservation> getParClient(int idClient) {
        return lister("WHERE r.id_client = ? ORDER BY r.date_creation DESC",
                new String[]{String.valueOf(idClient)});
    }

    @Override
    public Reservation getParId(int id) {
        List<Reservation> l = lister("WHERE r.id = ?", new String[]{String.valueOf(id)});
        return l.isEmpty() ? null : l.get(0);
    }

    @Override
    public int changerStatut(int id, StatutReservation s) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues v = new ContentValues();
            v.put("statut", s.name());
            int n = db.update("reservation", v, "id = ?", new String[]{String.valueOf(id)});
            // Départ / retour : on met aussi à jour le statut de la voiture
            // (attention : l'enum du membre 2 s'appelle StatutVoiture.LOUE, avec un seul E)
            if (n > 0 && (s == StatutReservation.EN_COURS || s == StatutReservation.TERMINEE)) {
                String statutVoiture = (s == StatutReservation.EN_COURS) ? "LOUE" : "DISPONIBLE";
                db.execSQL("UPDATE voiture SET statut = ? WHERE id = (SELECT id_voiture FROM reservation WHERE id = ?)",
                        new Object[]{statutVoiture, id});
            }
            db.setTransactionSuccessful();
            return n;
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public int modifierDates(int id, Date debut, Date fin, double prixTotal) {
        ContentValues v = new ContentValues();
        v.put("date_debut", debut.getTime());
        v.put("date_fin", fin.getTime());
        v.put("prix_total", prixTotal);
        return helper.getWritableDatabase().update("reservation", v, "id = ?", new String[]{String.valueOf(id)});
    }

    @Override
    public boolean estVoitureLibre(int idVoiture, Date debut, Date fin, int idReservationExclue) {
        // Chevauchement : début existant < fin demandée ET fin existante > début demandé
        long n = DatabaseUtils.longForQuery(helper.getReadableDatabase(),
                "SELECT COUNT(*) FROM reservation WHERE id_voiture = ? AND id <> ? "
                        + "AND statut IN ('EN_ATTENTE','CONFIRMEE','EN_COURS') "
                        + "AND date_debut < ? AND date_fin > ?",
                new String[]{String.valueOf(idVoiture), String.valueOf(idReservationExclue),
                        String.valueOf(fin.getTime()), String.valueOf(debut.getTime())});
        return n == 0;
    }

    @Override
    public double getPrixParJour(int idVoiture) {
        try (Cursor c = helper.getReadableDatabase().rawQuery(
                "SELECT prix_par_jour FROM voiture WHERE id = ?", new String[]{String.valueOf(idVoiture)})) {
            return c.moveToFirst() ? c.getDouble(0) : -1;
        }
    }

    // ---------- utilitaires ----------
    private List<Reservation> lister(String suffixeSql, String[] args) {
        List<Reservation> liste = new ArrayList<>();
        try (Cursor c = helper.getReadableDatabase().rawQuery(SELECT + suffixeSql, args)) {
            while (c.moveToNext()) liste.add(depuisCurseur(c));
        }
        return liste;
    }

    private Reservation depuisCurseur(Cursor c) {
        Reservation r = new Reservation();
        r.setId(c.getInt(c.getColumnIndexOrThrow("id")));
        r.setIdClient(c.getInt(c.getColumnIndexOrThrow("id_client")));
        r.setIdVoiture(c.getInt(c.getColumnIndexOrThrow("id_voiture")));
        r.setDateDebut(new Date(c.getLong(c.getColumnIndexOrThrow("date_debut"))));
        r.setDateFin(new Date(c.getLong(c.getColumnIndexOrThrow("date_fin"))));
        r.setPrixTotal(c.getDouble(c.getColumnIndexOrThrow("prix_total")));
        r.setDateCreation(new Date(c.getLong(c.getColumnIndexOrThrow("date_creation"))));
        r.setStatut(StatutReservation.valueOf(c.getString(c.getColumnIndexOrThrow("statut"))));
        r.setLibelleVoiture(c.getString(c.getColumnIndexOrThrow("libelle_voiture")));
        r.setNomClient(c.getString(c.getColumnIndexOrThrow("nom_client")));
        return r;
    }
}

