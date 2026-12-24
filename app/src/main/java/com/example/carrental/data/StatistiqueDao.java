package com.example.carrental.data;

import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import com.example.carrental.model.Statistiques;

public class StatistiqueDao implements IStatistiqueDao {

    private final DatabaseHelper helper;

    public StatistiqueDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    @Override
    public Statistiques getStatistiques() {
        SQLiteDatabase db = helper.getReadableDatabase();
        Statistiques s = new Statistiques();

        s.setNbTotalReservations((int) DatabaseUtils.queryNumEntries(db, "reservation"));
        s.setNbEnAttente((int) DatabaseUtils.queryNumEntries(db, "reservation", "statut = ?", new String[]{"EN_ATTENTE"}));
        s.setNbVoituresDisponibles((int) DatabaseUtils.queryNumEntries(db, "voiture", "statut = ?", new String[]{"DISPONIBLE"}));
        // Le rôle d'un client doit être enregistré comme "CLIENT" dans la table utilisateur
        s.setNbClients((int) DatabaseUtils.queryNumEntries(db, "utilisateur", "role = ?", new String[]{"CLIENT"}));

        long totalVoitures = DatabaseUtils.queryNumEntries(db, "voiture");
        // L'enum du membre 2 s'appelle StatutVoiture.LOUE (un seul E)
        long voituresLouees = DatabaseUtils.queryNumEntries(db, "voiture", "statut = ?", new String[]{"LOUE"});
        s.setTauxOccupation(totalVoitures == 0 ? 0 : voituresLouees * 100.0 / totalVoitures);

        try (Cursor c = db.rawQuery(
                "SELECT v.marque || ' ' || v.modele FROM reservation r "
                        + "JOIN voiture v ON v.id = r.id_voiture "
                        + "WHERE r.statut <> 'ANNULEE' "
                        + "GROUP BY v.id ORDER BY COUNT(*) DESC LIMIT 1", null)) {
            s.setVoitureLaPlusLouee(c.moveToFirst() ? c.getString(0) : "-");
        }
        return s;
    }
}

