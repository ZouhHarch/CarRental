package com.example.carrental.repository;



import android.content.Context;
import android.database.sqlite.SQLiteConstraintException;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.carrental.data.DatabaseHelper;
import com.example.carrental.data.IVoitureDao;
import com.example.carrental.data.Resource;
import com.example.carrental.data.VoitureDao;
import com.example.carrental.model.Categorie;
import com.example.carrental.model.CriteresRecherche;
import com.example.carrental.model.StatutVoiture;
import com.example.carrental.model.Voiture;

import java.util.Calendar;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Toutes les opérations SQLite sont exécutées sur un thread secondaire.
 * Les résultats sont publiés dans un LiveData<Resource<...>> (LOADING, SUCCESS, ERROR).
 * Les méthodes doivent être appelées depuis le thread principal (ViewModel).
 */
public class VoitureRepository implements IVoitureRepository {

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    private final IVoitureDao dao;

    public VoitureRepository(Context context) {
        this(new VoitureDao(DatabaseHelper.getInstance(context)));
    }

    public VoitureRepository(IVoitureDao dao) {
        this.dao = dao;
    }

    // =====================================================================
    // Voitures
    // =====================================================================

    @Override
    public LiveData<Resource<List<Voiture>>> getVoitures() {
        return executer(dao::getTout, null);
    }

    @Override
    public LiveData<Resource<List<Voiture>>> rechercher(CriteresRecherche criteres) {
        return executer(() -> dao.rechercher(criteres), null);
    }

    @Override
    public LiveData<Resource<Voiture>> getVoiture(int id) {
        return executer(() -> {
            Voiture v = dao.getParId(id);
            if (v == null) throw new IllegalStateException("Voiture introuvable.");
            return v;
        }, null);
    }

    @Override
    public LiveData<Resource<Voiture>> ajouter(Voiture voiture) {
        return executer(() -> {
            valider(voiture);
            long id = dao.inserer(voiture);
            if (id < 0) throw new IllegalStateException("Échec de l'ajout de la voiture.");
            voiture.setId((int) id);
            return voiture;
        }, "Cette immatriculation existe déjà.");
    }

    @Override
    public LiveData<Resource<Voiture>> modifier(Voiture voiture) {
        return executer(() -> {
            valider(voiture);
            int lignes = dao.modifier(voiture);
            if (lignes == 0) throw new IllegalStateException("Voiture introuvable.");
            return voiture;
        }, "Cette immatriculation existe déjà.");
    }

    @Override
    public LiveData<Resource<Boolean>> supprimer(int id) {
        return executer(() -> {
            int lignes = dao.supprimer(id);
            if (lignes == 0) throw new IllegalStateException("Voiture introuvable.");
            return true;
        }, "Impossible de supprimer : cette voiture est liée à des réservations.");
    }

    @Override
    public LiveData<Resource<Boolean>> changerStatut(int id, StatutVoiture statut) {
        return executer(() -> {
            int lignes = dao.changerStatut(id, statut);
            if (lignes == 0) throw new IllegalStateException("Voiture introuvable.");
            return true;
        }, null);
    }

    // =====================================================================
    // Catégories
    // =====================================================================

    @Override
    public LiveData<Resource<List<Categorie>>> getCategories() {
        return executer(dao::getCategories, null);
    }

    @Override
    public LiveData<Resource<Categorie>> ajouterCategorie(String libelle) {
        return executer(() -> {
            String nom = nettoyer(libelle);
            if (nom.isEmpty()) throw new IllegalArgumentException("Le nom de la catégorie est obligatoire.");
            long id = dao.insererCategorie(nom);
            return new Categorie((int) id, nom);
        }, "Cette catégorie existe déjà.");
    }

    @Override
    public LiveData<Resource<Categorie>> modifierCategorie(Categorie categorie) {
        return executer(() -> {
            String nom = nettoyer(categorie.getLibelle());
            if (nom.isEmpty()) throw new IllegalArgumentException("Le nom de la catégorie est obligatoire.");
            categorie.setLibelle(nom);
            int lignes = dao.modifierCategorie(categorie);
            if (lignes == 0) throw new IllegalStateException("Catégorie introuvable.");
            return categorie;
        }, "Cette catégorie existe déjà.");
    }

    @Override
    public LiveData<Resource<Boolean>> supprimerCategorie(int id) {
        return executer(() -> {
            int lignes = dao.supprimerCategorie(id);
            if (lignes == 0) throw new IllegalStateException("Catégorie introuvable.");
            return true;
        }, "Impossible de supprimer : des voitures utilisent cette catégorie.");
    }

    // =====================================================================
    // Outils internes
    // =====================================================================

    private void valider(Voiture v) {
        if (v == null) throw new IllegalArgumentException("Voiture invalide.");
        v.setMarque(nettoyer(v.getMarque()));
        v.setModele(nettoyer(v.getModele()));
        v.setImmatriculation(nettoyer(v.getImmatriculation()));

        if (v.getMarque().isEmpty()) throw new IllegalArgumentException("La marque est obligatoire.");
        if (v.getModele().isEmpty()) throw new IllegalArgumentException("Le modèle est obligatoire.");
        if (v.getImmatriculation().isEmpty())
            throw new IllegalArgumentException("L'immatriculation est obligatoire.");

        int anneeMax = Calendar.getInstance().get(Calendar.YEAR) + 1;
        if (v.getAnnee() < 1980 || v.getAnnee() > anneeMax)
            throw new IllegalArgumentException("L'année doit être comprise entre 1980 et " + anneeMax + ".");
        if (v.getNbPlaces() < 1 || v.getNbPlaces() > 60)
            throw new IllegalArgumentException("Le nombre de places doit être compris entre 1 et 60.");
        if (v.getPrixParJour() <= 0)
            throw new IllegalArgumentException("Le prix par jour doit être supérieur à 0.");
        if (v.getCarburant() == null || v.getBoite() == null || v.getStatut() == null)
            throw new IllegalArgumentException("Carburant, boîte et statut sont obligatoires.");
    }

    private String nettoyer(String s) {
        return s == null ? "" : s.trim();
    }

    /**
     * Lance la tâche sur le thread secondaire et renvoie un LiveData qui passe par LOADING puis SUCCESS/ERROR.
     *
     * @param messageContrainte message affiché en cas de violation de contrainte SQLite
     *                          (doublon, clé étrangère...), ou null pour le message par défaut.
     */
    private <T> LiveData<Resource<T>> executer(Callable<T> tache, String messageContrainte) {
        MutableLiveData<Resource<T>> live = new MutableLiveData<>();
        publier(live, Resource.<T>loading());
        EXECUTOR.execute(() -> {
            try {
                publier(live, Resource.success(tache.call()));
            } catch (SQLiteConstraintException e) {
                publier(live, Resource.<T>error(messageContrainte != null
                        ? messageContrainte : "Opération refusée par la base de données."));
            } catch (Exception e) {
                String message = e.getMessage() != null ? e.getMessage() : "Erreur inattendue.";
                publier(live, Resource.<T>error(message));
            }
        });
        return live;
    }

    private <T> void publier(MutableLiveData<Resource<T>> live, Resource<T> resultat) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            live.setValue(resultat);
        } else {
            live.postValue(resultat);
        }
    }
}
