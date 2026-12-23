package com.example.carrental.data;


import com.example.carrental.model.Categorie;
import com.example.carrental.model.CriteresRecherche;
import com.example.carrental.model.StatutVoiture;
import com.example.carrental.model.Voiture;

import java.util.List;

public interface IVoitureDao {

    long inserer(Voiture voiture);

    int modifier(Voiture voiture);

    int supprimer(int id);

    int changerStatut(int id, StatutVoiture statut);

    List<Voiture> getTout();

    Voiture getParId(int id);

    List<Voiture> rechercher(CriteresRecherche criteres);

    // ----- Catégories -----

    List<Categorie> getCategories();

    long insererCategorie(String libelle);

    int modifierCategorie(Categorie categorie);

    int supprimerCategorie(int id);
}
