package com.example.carrental.data;

import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.example.carrental.model.Statistiques;
import com.example.carrental.model.StatutReservation;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class StatistiqueDao implements IStatistiqueDao {

    private final DatabaseHelper helper;

    public StatistiqueDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public Statistiques getStatistiques() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Statistiques s = new Statistiques();

        // ----- Chiffres clés -----
        s.setNbTotalReservations((int) DatabaseUtils.queryNumEntries(db, "reservation"));
        s.setNbEnAttente((int) DatabaseUtils.queryNumEntries(db, "reservation", "statut = ?", new String[]{"EN_ATTENTE"}));
        s.setNbVoituresDisponibles((int) DatabaseUtils.queryNumEntries(db, "voiture", "statut = ?", new String[]{"DISPONIBLE"}));
        // Le rôle d'un client doit être enregistré comme "CLIENT" dans la table utilisateur
        s.setNbClients((int) DatabaseUtils.queryNumEntries(db, "utilisateur", "role = ?", new String[]{"CLIENT"}));

        // ----- Taux d'occupation -----
        long totalVoitures = DatabaseUtils.queryNumEntries(db, "voiture");
        // L'enum du membre 2 s'appelle StatutVoiture.LOUE (un seul E)
        long voituresLouees = DatabaseUtils.queryNumEntries(db, "voiture", "statut = ?", new String[]{"LOUE"});
        s.setNbVoituresTotal((int) totalVoitures);
        s.setNbVoituresLouees((int) voituresLouees);
        s.setTauxOccupation(totalVoitures == 0 ? 0 : voituresLouees * 100.0 / totalVoitures);

        // ----- Réservations par statut -----
        for (StatutReservation statut : StatutReservation.values()) {
            int n = (int) DatabaseUtils.queryNumEntries(db, "reservation", "statut = ?", new String[]{statut.name()});
            s.putStatut(statut, n);
        }

        // ----- Revenu estimé (réservations non annulées) -----
        try (Cursor c = db.rawQuery(
                "SELECT COALESCE(SUM(prix_total), 0) FROM reservation "
                        + "WHERE statut IN ('CONFIRMEE','EN_COURS','TERMINEE')", null)) {
            if (c.moveToFirst()) s.setRevenuEstime(c.getDouble(0));
        }

        // ----- Réservations créées par mois (6 derniers mois) -----
        SimpleDateFormat format = new SimpleDateFormat("MMM", Locale.FRANCE);
        Calendar debutMois = Calendar.getInstance();
        debutMois.set(Calendar.DAY_OF_MONTH, 1);
        debutMois.set(Calendar.HOUR_OF_DAY, 0);
        debutMois.set(Calendar.MINUTE, 0);
        debutMois.set(Calendar.SECOND, 0);
        debutMois.set(Calendar.MILLISECOND, 0);
        debutMois.add(Calendar.MONTH, -5);
        for (int i = 0; i < 6; i++) {
            Calendar finMois = (Calendar) debutMois.clone();
            finMois.add(Calendar.MONTH, 1);
            long n = DatabaseUtils.queryNumEntries(db, "reservation",
                    "date_creation >= ? AND date_creation < ?",
                    new String[]{String.valueOf(debutMois.getTimeInMillis()),
                            String.valueOf(finMois.getTimeInMillis())});
            s.addMois(format.format(debutMois.getTime()), (int) n);
            debutMois = finMois;
        }

        // ----- Top 3 des voitures les plus louées -----
        try (Cursor c = db.rawQuery(
                "SELECT v.marque || ' ' || v.modele, COUNT(*) FROM reservation r "
                        + "JOIN voiture v ON v.id = r.id_voiture "
                        + "WHERE r.statut <> 'ANNULEE' "
                        + "GROUP BY v.id ORDER BY COUNT(*) DESC LIMIT 3", null)) {
            while (c.moveToNext()) {
                s.addTop(c.getString(0), c.getInt(1));
            }
        }
        s.setVoitureLaPlusLouee(s.getTopVoitures().isEmpty() ? "-" : s.getTopVoitures().get(0));

        return s;
    }
}