package com.example.carrental.data;



import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import com.example.carrental.model.Boite;
import com.example.carrental.model.Carburant;
import com.example.carrental.model.Categorie;
import com.example.carrental.model.CriteresRecherche;
import com.example.carrental.model.StatutVoiture;
import com.example.carrental.model.Voiture;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class VoitureDao implements IVoitureDao {

    private static final String SEPARATEUR_PHOTOS = "|";

    private static final String SELECT_BASE =
            "SELECT v.*, c." + DatabaseHelper.C_CAT_LIBELLE + " AS categorie_libelle "
                    + "FROM " + DatabaseHelper.T_VOITURE + " v "
                    + "LEFT JOIN " + DatabaseHelper.T_CATEGORIE + " c "
                    + "ON v." + DatabaseHelper.C_V_CATEGORIE_ID + " = c." + DatabaseHelper.C_CAT_ID;

    private static final String ORDRE = " ORDER BY v.marque COLLATE NOCASE, v.modele COLLATE NOCASE";

    private final DatabaseHelper helper;

    public VoitureDao(DatabaseHelper helper) {
        this.helper = helper;
    }

    // =====================================================================
    // Voitures
    // =====================================================================

    @Override
    public long inserer(Voiture voiture) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.insertOrThrow(DatabaseHelper.T_VOITURE, null, versValeurs(voiture));
    }

    @Override
    public int modifier(Voiture voiture) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.update(DatabaseHelper.T_VOITURE, versValeurs(voiture),
                DatabaseHelper.C_V_ID + " = ?", new String[]{String.valueOf(voiture.getId())});
    }

    @Override
    public int supprimer(int id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(DatabaseHelper.T_VOITURE,
                DatabaseHelper.C_V_ID + " = ?", new String[]{String.valueOf(id)});
    }

    @Override
    public int changerStatut(int id, StatutVoiture statut) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.C_V_STATUT, statut.name());
        return db.update(DatabaseHelper.T_VOITURE, cv,
                DatabaseHelper.C_V_ID + " = ?", new String[]{String.valueOf(id)});
    }

    @Override
    public List<Voiture> getTout() {
        return lire(SELECT_BASE + ORDRE, null);
    }

    @Override
    public Voiture getParId(int id) {
        List<Voiture> liste = lire(SELECT_BASE + " WHERE v." + DatabaseHelper.C_V_ID + " = ?",
                new String[]{String.valueOf(id)});
        return liste.isEmpty() ? null : liste.get(0);
    }

    @Override
    public List<Voiture> rechercher(CriteresRecherche c) {
        List<String> conditions = new ArrayList<>();
        List<String> args = new ArrayList<>();

        if (c != null) {
            if (!TextUtils.isEmpty(c.getTexte()) && !c.getTexte().trim().isEmpty()) {
                conditions.add("(v.marque LIKE ? OR v.modele LIKE ? OR v.immatriculation LIKE ?)");
                String motif = "%" + c.getTexte().trim() + "%";
                args.add(motif);
                args.add(motif);
                args.add(motif);
            }
            if (c.getCategorieId() > 0) {
                conditions.add("v." + DatabaseHelper.C_V_CATEGORIE_ID + " = ?");
                args.add(String.valueOf(c.getCategorieId()));
            }
            if (c.getCarburant() != null) {
                conditions.add("v." + DatabaseHelper.C_V_CARBURANT + " = ?");
                args.add(c.getCarburant().name());
            }
            if (c.getBoite() != null) {
                conditions.add("v." + DatabaseHelper.C_V_BOITE + " = ?");
                args.add(c.getBoite().name());
            }
            if (c.getStatut() != null) {
                conditions.add("v." + DatabaseHelper.C_V_STATUT + " = ?");
                args.add(c.getStatut().name());
            }
            if (c.getPrixMax() > 0) {
                conditions.add("v." + DatabaseHelper.C_V_PRIX + " <= ?");
                args.add(String.valueOf(c.getPrixMax()));
            }
            if (c.getNbPlacesMin() > 0) {
                conditions.add("v." + DatabaseHelper.C_V_PLACES + " >= ?");
                args.add(String.valueOf(c.getNbPlacesMin()));
            }
        }

        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(TextUtils.join(" AND ", conditions));
        }
        sql.append(ORDRE);
        return lire(sql.toString(), args.isEmpty() ? null : args.toArray(new String[0]));
    }

    // =====================================================================
    // Catégories
    // =====================================================================

    @Override
    public List<Categorie> getCategories() {
        List<Categorie> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cur = db.rawQuery("SELECT " + DatabaseHelper.C_CAT_ID + ", " + DatabaseHelper.C_CAT_LIBELLE
                + " FROM " + DatabaseHelper.T_CATEGORIE + " ORDER BY " + DatabaseHelper.C_CAT_LIBELLE
                + " COLLATE NOCASE", null)) {
            while (cur.moveToNext()) {
                liste.add(new Categorie(cur.getInt(0), cur.getString(1)));
            }
        }
        return liste;
    }

    @Override
    public long insererCategorie(String libelle) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.C_CAT_LIBELLE, libelle);
        return db.insertOrThrow(DatabaseHelper.T_CATEGORIE, null, cv);
    }

    @Override
    public int modifierCategorie(Categorie categorie) {
        SQLiteDatabase db = helper.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.C_CAT_LIBELLE, categorie.getLibelle());
        return db.update(DatabaseHelper.T_CATEGORIE, cv,
                DatabaseHelper.C_CAT_ID + " = ?", new String[]{String.valueOf(categorie.getId())});
    }

    @Override
    public int supprimerCategorie(int id) {
        SQLiteDatabase db = helper.getWritableDatabase();
        return db.delete(DatabaseHelper.T_CATEGORIE,
                DatabaseHelper.C_CAT_ID + " = ?", new String[]{String.valueOf(id)});
    }

    // =====================================================================
    // Conversions
    // =====================================================================

    private List<Voiture> lire(String sql, String[] args) {
        List<Voiture> liste = new ArrayList<>();
        SQLiteDatabase db = helper.getReadableDatabase();
        try (Cursor cur = db.rawQuery(sql, args)) {
            while (cur.moveToNext()) {
                liste.add(depuisCurseur(cur));
            }
        }
        return liste;
    }

    private ContentValues versValeurs(Voiture v) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.C_V_MARQUE, v.getMarque());
        cv.put(DatabaseHelper.C_V_MODELE, v.getModele());
        cv.put(DatabaseHelper.C_V_ANNEE, v.getAnnee());
        cv.put(DatabaseHelper.C_V_IMMAT, v.getImmatriculation());
        cv.put(DatabaseHelper.C_V_PLACES, v.getNbPlaces());
        cv.put(DatabaseHelper.C_V_PRIX, v.getPrixParJour());
        cv.put(DatabaseHelper.C_V_PHOTOS, TextUtils.join(SEPARATEUR_PHOTOS, v.getPhotos()));
        cv.put(DatabaseHelper.C_V_CARBURANT, v.getCarburant().name());
        cv.put(DatabaseHelper.C_V_BOITE, v.getBoite().name());
        cv.put(DatabaseHelper.C_V_STATUT, v.getStatut().name());
        if (v.getCategorie() != null && v.getCategorie().getId() > 0) {
            cv.put(DatabaseHelper.C_V_CATEGORIE_ID, v.getCategorie().getId());
        } else {
            cv.putNull(DatabaseHelper.C_V_CATEGORIE_ID);
        }
        return cv;
    }

    private Voiture depuisCurseur(Cursor cur) {
        Voiture v = new Voiture();
        v.setId(cur.getInt(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_ID)));
        v.setMarque(cur.getString(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_MARQUE)));
        v.setModele(cur.getString(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_MODELE)));
        v.setAnnee(cur.getInt(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_ANNEE)));
        v.setImmatriculation(cur.getString(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_IMMAT)));
        v.setNbPlaces(cur.getInt(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_PLACES)));
        v.setPrixParJour(cur.getDouble(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_PRIX)));
        v.setCarburant(Carburant.fromString(cur.getString(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_CARBURANT))));
        v.setBoite(Boite.fromString(cur.getString(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_BOITE))));
        v.setStatut(StatutVoiture.fromString(cur.getString(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_STATUT))));

        String photos = cur.getString(cur.getColumnIndexOrThrow(DatabaseHelper.C_V_PHOTOS));
        if (photos == null || photos.isEmpty()) {
            v.setPhotos(new ArrayList<>());
        } else {
            v.setPhotos(new ArrayList<>(Arrays.asList(photos.split("\\" + SEPARATEUR_PHOTOS))));
        }

        int idxCat = cur.getColumnIndexOrThrow(DatabaseHelper.C_V_CATEGORIE_ID);
        if (!cur.isNull(idxCat)) {
            v.setCategorie(new Categorie(cur.getInt(idxCat),
                    cur.getString(cur.getColumnIndexOrThrow("categorie_libelle"))));
        }
        return v;
    }
}