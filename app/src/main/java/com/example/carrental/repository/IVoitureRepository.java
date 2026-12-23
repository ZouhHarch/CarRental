package com.example.carrental.repository;



import androidx.lifecycle.LiveData;

import com.example.carrental.data.Resource;
import com.example.carrental.model.Categorie;
import com.example.carrental.model.CriteresRecherche;
import com.example.carrental.model.StatutVoiture;
import com.example.carrental.model.Voiture;

import java.util.List;

public interface IVoitureRepository {

    LiveData<Resource<List<Voiture>>> getVoitures();

    LiveData<Resource<List<Voiture>>> rechercher(CriteresRecherche criteres);

    LiveData<Resource<Voiture>> getVoiture(int id);

    LiveData<Resource<Voiture>> ajouter(Voiture voiture);

    LiveData<Resource<Voiture>> modifier(Voiture voiture);

    LiveData<Resource<Boolean>> supprimer(int id);

    /** Utilisée aussi par le Membre 3 : LOUE au départ d'une location, DISPONIBLE au retour. */
    LiveData<Resource<Boolean>> changerStatut(int id, StatutVoiture statut);

    LiveData<Resource<List<Categorie>>> getCategories();

    LiveData<Resource<Categorie>> ajouterCategorie(String libelle);

    LiveData<Resource<Categorie>> modifierCategorie(Categorie categorie);

    LiveData<Resource<Boolean>> supprimerCategorie(int id);
}
