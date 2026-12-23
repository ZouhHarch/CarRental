package com.example.carrental.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.example.carrental.data.Resource;
import com.example.carrental.data.Status;
import com.example.carrental.model.*;
import com.example.carrental.repository.AuthRepository;

public class AuthViewModel extends AndroidViewModel {
    private final AuthRepository repo;
    private final MediatorLiveData<Resource<Utilisateur>> utilisateur = new MediatorLiveData<>();

    public AuthViewModel(@NonNull Application app) {
        super(app);
        repo = new AuthRepository(app);
    }

    public LiveData<Resource<Utilisateur>> getUtilisateur() { return utilisateur; }
    public void seConnecter(String email, String mdp) { suivre(repo.seConnecter(email, mdp)); }
    public void sInscrire(Client c) { suivre(repo.sInscrire(c)); }
    public String getRoleConnecte() { return repo.getRoleConnecte(); }
    public void seDeconnecter() { repo.seDeconnecter(); }

    private void suivre(LiveData<Resource<Utilisateur>> source) {
        utilisateur.addSource(source, r -> {
            utilisateur.setValue(r);
            if (r.getStatus() != Status.LOADING) utilisateur.removeSource(source);
        });
    }
}