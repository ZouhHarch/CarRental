package com.example.carrental.repository;

import androidx.lifecycle.LiveData;
import com.example.carrental.data.Resource;
import com.example.carrental.model.*;
import java.util.List;

public interface IUtilisateurRepository {
    // Méthodes du diagramme
    LiveData<Resource<Utilisateur>> modifierProfil(Utilisateur u);
    LiveData<Resource<List<Client>>> getClients();
    LiveData<Resource<List<Agent>>> getAgents();
    LiveData<Resource<Agent>> ajouterAgent(Agent a);
    LiveData<Resource<Void>> supprimerAgent(int id);
    LiveData<Resource<Utilisateur>> changerMotDePasse(Utilisateur u, String ancien, String nouveau);

    // Ajouts nécessaires au profil (à reporter dans le diagramme)
    LiveData<Resource<Utilisateur>> getProfil();
    void seDeconnecter();
}