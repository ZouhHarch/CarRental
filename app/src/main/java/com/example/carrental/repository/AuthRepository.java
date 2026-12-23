package com.example.carrental.repository;

import android.content.Context;
import androidx.lifecycle.*;
import com.example.carrental.data.*;
import com.example.carrental.model.*;
import java.util.concurrent.*;

public class AuthRepository {
    private final IUtilisateurDao dao;
    private final SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public AuthRepository(Context c) {
        dao = new UtilisateurDao(c);
        session = new SessionManager(c);
    }

    public LiveData<Resource<Utilisateur>> seConnecter(String email, String mdp) {
        MutableLiveData<Resource<Utilisateur>> res = new MutableLiveData<>(Resource.loading());
        executor.execute(() -> {
            Utilisateur u = dao.trouverParEmail(email);
            if (u == null || !PasswordUtil.verifier(mdp, u.getMotDePasse())) {
                res.postValue(Resource.error("Email ou mot de passe incorrect"));
            } else {
                session.sauvegarder(u);
                res.postValue(Resource.success(u));
            }
        });
        return res;
    }

    public LiveData<Resource<Utilisateur>> sInscrire(Client client) {
        MutableLiveData<Resource<Utilisateur>> res = new MutableLiveData<>(Resource.loading());
        executor.execute(() -> {
            if (dao.trouverParEmail(client.getEmail()) != null) {
                res.postValue(Resource.error("Cet email est déjà utilisé"));
                return;
            }
            client.setMotDePasse(PasswordUtil.hacher(client.getMotDePasse()));
            long id = dao.inserer(client);
            if (id == -1) {
                res.postValue(Resource.error("Inscription impossible"));
                return;
            }
            client.setId((int) id);
            session.sauvegarder(client);
            res.postValue(Resource.success(client));
        });
        return res;
    }

    public String getRoleConnecte() { return session.getRole(); }
    public void seDeconnecter() { session.effacer(); }
}