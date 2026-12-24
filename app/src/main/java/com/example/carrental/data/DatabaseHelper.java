package com.example.carrental.data;


import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.carrental.model.Boite;
import com.example.carrental.model.Carburant;
import com.example.carrental.model.StatutVoiture;

import java.util.Locale;

/**
 * CLASSE PARTAGÉE entre les 3 membres : une seule base SQLite pour toute l'application.
 * Chaque membre ajoute SA méthode creerTables...() et l'appelle dans onCreate().
 * Membre 2 : tables "categorie" et "voiture".
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "carrental.db";
    public static final int DB_VERSION = 3;

    // ===== Membre 2 : table categorie =====
    public static final String T_CATEGORIE = "categorie";
    public static final String C_CAT_ID = "id";
    public static final String C_CAT_LIBELLE = "libelle";

    // ===== Membre 2 : table voiture =====
    public static final String T_VOITURE = "voiture";
    public static final String C_V_ID = "id";
    public static final String C_V_MARQUE = "marque";
    public static final String C_V_MODELE = "modele";
    public static final String C_V_ANNEE = "annee";
    public static final String C_V_IMMAT = "immatriculation";
    public static final String C_V_PLACES = "nb_places";
    public static final String C_V_PRIX = "prix_par_jour";
    public static final String C_V_PHOTOS = "photos";
    public static final String C_V_CARBURANT = "carburant";
    public static final String C_V_BOITE = "boite";
    public static final String C_V_STATUT = "statut";
    public static final String C_V_CATEGORIE_ID = "categorie_id";

    // ===== Membre 3 : table reservation =====
    public static final String T_RESERVATION = "reservation";
    public static final String C_R_ID = "id";
    public static final String C_R_CLIENT = "id_client";
    public static final String C_R_VOITURE = "id_voiture";
    public static final String C_R_DEBUT = "date_debut";
    public static final String C_R_FIN = "date_fin";
    public static final String C_R_PRIX = "prix_total";
    public static final String C_R_CREATION = "date_creation";
    public static final String C_R_STATUT = "statut";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        creerTablesVoitures(db);          // Membre 2
        creerTablesUtilisateurs(db);      // Membre 1
        creerTablesReservations(db);      // Membre 3 (FOREIGN KEY vers voiture(id) et utilisateur(id))
        insererDonneesDemoVoitures(db);   // Données de test : à supprimer avant la remise finale
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienneVersion, int nouvelleVersion) {
        // Simple pour un projet académique : on recrée tout.
        // Ordre important : la table qui référence les autres (reservation) est supprimée en premier.
        db.execSQL("DROP TABLE IF EXISTS " + T_RESERVATION);
        db.execSQL("DROP TABLE IF EXISTS utilisateur");
        db.execSQL("DROP TABLE IF EXISTS " + T_VOITURE);
        db.execSQL("DROP TABLE IF EXISTS " + T_CATEGORIE);
        onCreate(db);
    }

    // =====================================================================
    // MEMBRE 1
    // =====================================================================
    private void creerTablesUtilisateurs(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE utilisateur (id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nom TEXT NOT NULL, prenom TEXT NOT NULL, email TEXT NOT NULL UNIQUE, "
                + "telephone TEXT, mot_de_passe TEXT NOT NULL, role TEXT NOT NULL, "
                + "numero_permis TEXT, date_naissance INTEGER, matricule TEXT)");

        ContentValues cv = new ContentValues();
        cv.put("nom", "Admin");
        cv.put("prenom", "Principal");
        cv.put("email", "admin@carrental.ma");
        cv.put("mot_de_passe", PasswordUtil.hacher("admin123")); // compte de test
        cv.put("role", "ADMIN");
        db.insert("utilisateur", null, cv);
    }

    // =====================================================================
    // MEMBRE 2
    // =====================================================================

    private void creerTablesVoitures(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_CATEGORIE + " ("
                + C_CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + C_CAT_LIBELLE + " TEXT NOT NULL UNIQUE)");

        db.execSQL("CREATE TABLE " + T_VOITURE + " ("
                + C_V_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + C_V_MARQUE + " TEXT NOT NULL, "
                + C_V_MODELE + " TEXT NOT NULL, "
                + C_V_ANNEE + " INTEGER NOT NULL, "
                + C_V_IMMAT + " TEXT NOT NULL UNIQUE, "
                + C_V_PLACES + " INTEGER NOT NULL, "
                + C_V_PRIX + " REAL NOT NULL, "
                + C_V_PHOTOS + " TEXT, "
                + C_V_CARBURANT + " TEXT NOT NULL, "
                + C_V_BOITE + " TEXT NOT NULL, "
                + C_V_STATUT + " TEXT NOT NULL, "
                + C_V_CATEGORIE_ID + " INTEGER, "
                + "FOREIGN KEY(" + C_V_CATEGORIE_ID + ") REFERENCES " + T_CATEGORIE + "(" + C_CAT_ID + "))");
    }

    private void insererDonneesDemoVoitures(SQLiteDatabase db) {
        long eco = insererCategorie(db, "Économique");
        long compacte = insererCategorie(db, "Compacte");
        long berline = insererCategorie(db, "Berline");
        long suv = insererCategorie(db, "SUV");
        long luxe = insererCategorie(db, "Luxe");
        insererCategorie(db, "Utilitaire");

        insererVoiture(db, "Dacia", "Logan", 2022, "12345-A-6", 5, 250,
                Carburant.DIESEL, Boite.MANUELLE, StatutVoiture.DISPONIBLE, eco);
        insererVoiture(db, "Renault", "Clio 5", 2023, "23456-B-6", 5, 300,
                Carburant.ESSENCE, Boite.MANUELLE, StatutVoiture.DISPONIBLE, compacte);
        insererVoiture(db, "Peugeot", "208", 2021, "34567-C-6", 5, 320,
                Carburant.DIESEL, Boite.MANUELLE, StatutVoiture.LOUE, compacte);
        insererVoiture(db, "Toyota", "Yaris Hybride", 2023, "45678-D-6", 5, 380,
                Carburant.HYBRIDE, Boite.AUTOMATIQUE, StatutVoiture.DISPONIBLE, compacte);
        insererVoiture(db, "Skoda", "Octavia", 2022, "56789-E-6", 5, 450,
                Carburant.DIESEL, Boite.AUTOMATIQUE, StatutVoiture.DISPONIBLE, berline);
        insererVoiture(db, "Hyundai", "Tucson", 2023, "67890-F-6", 5, 600,
                Carburant.DIESEL, Boite.AUTOMATIQUE, StatutVoiture.EN_MAINTENANCE, suv);
        insererVoiture(db, "Mercedes", "Classe C", 2022, "78901-G-6", 5, 1200,
                Carburant.ESSENCE, Boite.AUTOMATIQUE, StatutVoiture.DISPONIBLE, luxe);
    }

    private long insererCategorie(SQLiteDatabase db, String libelle) {
        ContentValues cv = new ContentValues();
        cv.put(C_CAT_LIBELLE, libelle);
        return db.insert(T_CATEGORIE, null, cv);
    }

    private void insererVoiture(SQLiteDatabase db, String marque, String modele, int annee,
                                String immat, int places, double prix, Carburant carburant,
                                Boite boite, StatutVoiture statut, long categorieId) {
        ContentValues cv = new ContentValues();
        cv.put(C_V_MARQUE, marque);
        cv.put(C_V_MODELE, modele);
        cv.put(C_V_ANNEE, annee);
        cv.put(C_V_IMMAT, immat);
        cv.put(C_V_PLACES, places);
        cv.put(C_V_PRIX, prix);
        // Photo dans res/drawable, nommée marque_modele (ex : dacia_logan)
        String nomImage = (marque + "_" + modele).toLowerCase(Locale.ROOT).replace(" ", "_");
        cv.put(C_V_PHOTOS, "android.resource://com.example.carrental/drawable/" + nomImage);
        cv.put(C_V_CARBURANT, carburant.name());
        cv.put(C_V_BOITE, boite.name());
        cv.put(C_V_STATUT, statut.name());
        cv.put(C_V_CATEGORIE_ID, categorieId);
        db.insert(T_VOITURE, null, cv);
    }

    // =====================================================================
    // MEMBRE 3 : table reservation
    // =====================================================================
    private void creerTablesReservations(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_RESERVATION + " ("
                + C_R_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + C_R_CLIENT + " INTEGER NOT NULL, "
                + C_R_VOITURE + " INTEGER NOT NULL, "
                + C_R_DEBUT + " INTEGER NOT NULL, "
                + C_R_FIN + " INTEGER NOT NULL, "
                + C_R_PRIX + " REAL NOT NULL, "
                + C_R_CREATION + " INTEGER NOT NULL, "
                + C_R_STATUT + " TEXT NOT NULL DEFAULT 'EN_ATTENTE', "
                + "FOREIGN KEY(" + C_R_CLIENT + ") REFERENCES utilisateur(id), "
                + "FOREIGN KEY(" + C_R_VOITURE + ") REFERENCES " + T_VOITURE + "(" + C_V_ID + "))");
    }
}