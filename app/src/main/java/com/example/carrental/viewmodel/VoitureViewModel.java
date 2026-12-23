package com.example.carrental.viewmodel;


import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;

import com.example.carrental.data.Resource;
import com.example.carrental.data.Status;
import com.example.carrental.model.Categorie;
import com.example.carrental.model.CriteresRecherche;
import com.example.carrental.model.StatutVoiture;
import com.example.carrental.model.Voiture;
import com.example.carrental.repository.IVoitureRepository;
import com.example.carrental.repository.VoitureRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ViewModel partagé par les écrans du module Voitures (portée : CarActivity).
 * AndroidViewModel => pas besoin de ViewModelFactory : new ViewModelProvider(activity).get(VoitureViewModel.class)
 */
public class VoitureViewModel extends AndroidViewModel {

    private final IVoitureRepository repository;

    private final MediatorLiveData<Resource<List<Voiture>>> voitures = new MediatorLiveData<>();
    private final MediatorLiveData<Resource<List<Categorie>>> categories = new MediatorLiveData<>();
    private final MediatorLiveData<Resource<Voiture>> voitureSelectionnee = new MediatorLiveData<>();
    /** Résultat des opérations d'écriture : data = message de succès, message = message d'erreur. */
    private final MediatorLiveData<Resource<String>> operation = new MediatorLiveData<>();

    private final Map<MediatorLiveData<?>, LiveData<?>> sources = new HashMap<>();
    private final CriteresRecherche criteres = new CriteresRecherche();

    public VoitureViewModel(@NonNull Application application) {
        super(application);
        repository = new VoitureRepository(application);
    }

    // =====================================================================
    // Lecture
    // =====================================================================

    public LiveData<Resource<List<Voiture>>> getVoitures() {
        return voitures;
    }

    public LiveData<Resource<List<Categorie>>> getCategories() {
        return categories;
    }

    public LiveData<Resource<Voiture>> getVoitureSelectionnee() {
        return voitureSelectionnee;
    }

    public LiveData<Resource<String>> getOperation() {
        return operation;
    }

    public CriteresRecherche getCriteres() {
        return criteres;
    }

    public void reinitialiserCriteres() {
        criteres.reinitialiser();
    }

    /** Recharge la liste avec les critères courants. */
    public void chargerVoitures() {
        brancher(voitures, repository.rechercher(criteres.copie()));
    }

    public void rechercher(CriteresRecherche nouveauxCriteres) {
        criteres.setTexte(nouveauxCriteres.getTexte());
        criteres.setCategorieId(nouveauxCriteres.getCategorieId());
        criteres.setCarburant(nouveauxCriteres.getCarburant());
        criteres.setBoite(nouveauxCriteres.getBoite());
        criteres.setStatut(nouveauxCriteres.getStatut());
        criteres.setPrixMax(nouveauxCriteres.getPrixMax());
        criteres.setNbPlacesMin(nouveauxCriteres.getNbPlacesMin());
        chargerVoitures();
    }

    public void chargerDetail(int idVoiture) {
        voitureSelectionnee.setValue(null);
        brancher(voitureSelectionnee, repository.getVoiture(idVoiture));
    }

    public void chargerCategories() {
        brancher(categories, repository.getCategories());
    }

    // =====================================================================
    // Écriture
    // =====================================================================

    public void ajouter(Voiture voiture) {
        executerOperation(repository.ajouter(voiture), "Voiture ajoutée avec succès.");
    }

    public void modifier(Voiture voiture) {
        executerOperation(repository.modifier(voiture), "Voiture modifiée avec succès.");
    }

    public void supprimer(int idVoiture) {
        executerOperation(repository.supprimer(idVoiture), "Voiture supprimée.");
    }

    public void changerStatut(int idVoiture, StatutVoiture statut) {
        executerOperation(repository.changerStatut(idVoiture, statut), "Statut mis à jour.");
    }

    public void ajouterCategorie(String libelle) {
        executerOperation(repository.ajouterCategorie(libelle), "Catégorie ajoutée.");
    }

    public void modifierCategorie(Categorie categorie) {
        executerOperation(repository.modifierCategorie(categorie), "Catégorie modifiée.");
    }

    public void supprimerCategorie(int idCategorie) {
        executerOperation(repository.supprimerCategorie(idCategorie), "Catégorie supprimée.");
    }

    /** À appeler quand l'écran a affiché le message (évite de le réafficher après une rotation). */
    public void operationTerminee() {
        operation.setValue(null);
    }

    // =====================================================================
    // Outils internes
    // =====================================================================

    /** Remplace la source précédente d'un MediatorLiveData par la nouvelle (évite les doublons). */
    @SuppressWarnings("unchecked")
    private <T> void brancher(MediatorLiveData<Resource<T>> cible, LiveData<Resource<T>> source) {
        LiveData<Resource<T>> ancienne = (LiveData<Resource<T>>) sources.get(cible);
        if (ancienne != null) {
            cible.removeSource(ancienne);
        }
        sources.put(cible, source);
        cible.addSource(source, cible::setValue);
    }

    private <T> void executerOperation(LiveData<Resource<T>> source, String messageSucces) {
        operation.addSource(source, resultat -> {
            if (resultat.getStatus() == Status.LOADING) {
                operation.setValue(Resource.<String>loading());
                return;
            }
            operation.removeSource(source);
            if (resultat.getStatus() == Status.SUCCESS) {
                operation.setValue(Resource.success(messageSucces));
                // Rafraîchit les listes affichées
                chargerVoitures();
                chargerCategories();
            } else {
                operation.setValue(Resource.<String>error(resultat.getMessage()));
            }
        });
    }
}
