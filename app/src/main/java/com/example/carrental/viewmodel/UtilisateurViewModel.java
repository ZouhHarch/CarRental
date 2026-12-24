package com.example.carrental.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.carrental.data.Resource;
import com.example.carrental.model.Utilisateur;
import com.example.carrental.repository.UtilisateurRepository;
import com.example.carrental.repository.IUtilisateurRepository;

public class UtilisateurViewModel extends AndroidViewModel {
    private final IUtilisateurRepository repo;

    public UtilisateurViewModel(@NonNull Application app) {
        super(app);
        repo = new UtilisateurRepository(app);
    }
    public LiveData<Resource<Utilisateur>> changerMotDePasse(Utilisateur u, String ancien, String nouveau) {
        return repo.changerMotDePasse(u, ancien, nouveau);
    }

    public LiveData<Resource<Utilisateur>> getProfil() { return repo.getProfil(); }
    public LiveData<Resource<Utilisateur>> modifierProfil(Utilisateur u) { return repo.modifierProfil(u); }
    public void seDeconnecter() { repo.seDeconnecter(); }
}