package com.example.carrental.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.carrental.data.IReservationDao;
import com.example.carrental.data.Resource;
import com.example.carrental.model.Reservation;
import com.example.carrental.model.StatutReservation;
import com.example.carrental.util.DateHelper;

import java.util.Date;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReservationRepository implements IReservationRepository {

    private final IReservationDao dao;
    // SQLite ne doit pas être appelé sur le thread principal : on utilise un thread séparé
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ReservationRepository(IReservationDao dao) {
        this.dao = dao;
    }

    @Override
    public LiveData<Resource<Reservation>> creer(Reservation r) {
        return async(() -> {
            verifierDates(r.getDateDebut(), r.getDateFin());
            if (!dao.estVoitureLibre(r.getIdVoiture(), r.getDateDebut(), r.getDateFin(), 0)) {
                throw new IllegalStateException("Cette voiture est déjà réservée sur ces dates.");
            }
            double prixParJour = dao.getPrixParJour(r.getIdVoiture());
            if (prixParJour < 0) throw new IllegalStateException("Voiture introuvable.");

            r.setPrixTotal(r.calculerPrixTotal(prixParJour));
            r.setStatut(StatutReservation.EN_ATTENTE);
            r.setDateCreation(new Date());
            long id = dao.inserer(r);
            if (id < 0) throw new IllegalStateException("Échec de l'enregistrement de la réservation.");
            r.setId((int) id);
            return r;
        });
    }

    @Override
    public LiveData<Resource<List<Reservation>>> getParClient(int idClient) {
        return async(() -> dao.getParClient(idClient));
    }

    @Override
    public LiveData<Resource<List<Reservation>>> getToutes() {
        return async(dao::getTout);
    }

    @Override
    public LiveData<Resource<Reservation>> changerStatut(int id, StatutReservation nouveau) {
        return async(() -> {
            Reservation r = dao.getParId(id);
            if (r == null) throw new IllegalStateException("Réservation introuvable.");
            // Le modèle vérifie que la transition de statut est autorisée
            switch (nouveau) {
                case CONFIRMEE: r.confirmer(); break;
                case EN_COURS:  r.demarrer();  break;
                case TERMINEE:  r.terminer();  break;
                case ANNULEE:   r.annuler();   break;
                default: throw new IllegalArgumentException("Changement de statut non autorisé.");
            }
            dao.changerStatut(id, r.getStatut());
            return r;
        });
    }

    @Override
    public LiveData<Resource<Reservation>> modifierDates(int id, Date debut, Date fin) {
        return async(() -> {
            Reservation r = dao.getParId(id);
            if (r == null) throw new IllegalStateException("Réservation introuvable.");
            if (r.getStatut() != StatutReservation.EN_ATTENTE) {
                throw new IllegalStateException("Seule une réservation en attente peut être modifiée.");
            }
            verifierDates(debut, fin);
            if (!dao.estVoitureLibre(r.getIdVoiture(), debut, fin, id)) {
                throw new IllegalStateException("Cette voiture est déjà réservée sur ces dates.");
            }
            r.setDateDebut(debut);
            r.setDateFin(fin);
            r.setPrixTotal(r.calculerPrixTotal(dao.getPrixParJour(r.getIdVoiture())));
            dao.modifierDates(id, debut, fin, r.getPrixTotal());
            return r;
        });
    }

    // ---------- utilitaires ----------
    private void verifierDates(Date debut, Date fin) {
        if (debut == null || fin == null) throw new IllegalArgumentException("Les dates sont obligatoires.");
        if (!fin.after(debut)) throw new IllegalArgumentException("La date de fin doit être après la date de début.");
        if (debut.before(DateHelper.aujourdhui())) throw new IllegalArgumentException("La date de début est dans le passé.");
    }

    /** Exécute la tâche en arrière-plan et publie LOADING puis SUCCESS ou ERROR. */
    private <T> LiveData<Resource<T>> async(Callable<T> tache) {
        MutableLiveData<Resource<T>> result = new MutableLiveData<>();
        result.setValue(Resource.loading());
        executor.execute(() -> {
            try {
                result.postValue(Resource.success(tache.call()));
            } catch (Exception e) {
                String message = e.getMessage() != null ? e.getMessage() : "Une erreur est survenue.";
                result.postValue(Resource.error(message));
            }
        });
        return result;
    }
}