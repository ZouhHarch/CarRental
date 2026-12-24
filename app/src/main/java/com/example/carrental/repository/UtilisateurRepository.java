package com.example.carrental.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.carrental.data.*;
import com.example.carrental.model.*;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class UtilisateurRepository implements IUtilisateurRepository {
    private final IUtilisateurDao dao;
    private final SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public UtilisateurRepository(Context c) {
        dao = new UtilisateurDao(c);
        session = new SessionManager(c);
    }

    @Override
    public LiveData<Resource<Utilisateur>> getProfil() {
        MutableLiveData<Resource<Utilisateur>> res = new MutableLiveData<>(Resource.loading());
        executor.execute(() -> {
            Utilisateur u = dao.trouverParEmail(session.getEmail());
            res.postValue(u == null ? Resource.error("Compte introuvable") : Resource.success(u));
        });
        return res;
    }

    @Override
    public LiveData<Resource<Utilisateur>> modifierProfil(Utilisateur u) {
        MutableLiveData<Resource<Utilisateur>> res = new MutableLiveData<>(Resource.loading());
        executor.execute(() -> res.postValue(dao.modifier(u) == 1
                ? Resource.success(u) : Resource.error("Modification impossible")));
        return res;
    }

    @Override
    public LiveData<Resource<List<Client>>> getClients() {
        MutableLiveData<Resource<List<Client>>> res = new MutableLiveData<>(Resource.loading());
        executor.execute(() -> res.postValue(Resource.success(dao.getClients())));
        return res;
    }

    @Override
    public LiveData<Resource<List<Agent>>> getAgents() {
        MutableLiveData<Resource<List<Agent>>> res = new MutableLiveData<>(Resource.loading());
        executor.execute(() -> res.postValue(Resource.success(dao.getAgents())));
        return res;
    }

    @Override
    public LiveData<Resource<Agent>> ajouterAgent(Agent a) {
        MutableLiveData<Resource<Agent>> res = new MutableLiveData<>(Resource.loading());
        executor.execute(() -> {
            if (dao.trouverParEmail(a.getEmail()) != null) {
                res.postValue(Resource.error("Cet email est déjà utilisé"));
                return;
            }
            a.setMotDePasse(PasswordUtil.hacher(a.getMotDePasse()));
            long id = dao.inserer(a);
            if (id == -1) {
                res.postValue(Resource.error("Ajout impossible"));
                return;
            }
            a.setId((int) id);
            res.postValue(Resource.success(a));
        });
        return res;
    }

    @Override
    public LiveData<Resource<Void>> supprimerAgent(int id) {
        MutableLiveData<Resource<Void>> res = new MutableLiveData<>(Resource.loading());
        executor.execute(() -> res.postValue(dao.supprimer(id) == 1
                ? Resource.success(null) : Resource.error("Suppression impossible")));
        return res;
    }

    @Override
    public void seDeconnecter() { session.effacer(); }
    @Override
    public LiveData<Resource<Utilisateur>> changerMotDePasse(Utilisateur u, String ancien, String nouveau) {
        MutableLiveData<Resource<Utilisateur>> res = new MutableLiveData<>(Resource.loading());
        executor.execute(() -> {
            if (!PasswordUtil.verifier(ancien, u.getMotDePasse())) {
                res.postValue(Resource.error("Mot de passe actuel incorrect"));
                return;
            }
            u.setMotDePasse(PasswordUtil.hacher(nouveau));
            res.postValue(dao.modifier(u) == 1
                    ? Resource.success(u) : Resource.error("Modification impossible"));
        });
        return res;
    }
}