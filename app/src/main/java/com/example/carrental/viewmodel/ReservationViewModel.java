package com.example.carrental.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.example.carrental.data.Resource;
import com.example.carrental.data.Status;
import com.example.carrental.model.Reservation;
import com.example.carrental.model.StatutReservation;
import com.example.carrental.repository.IReservationRepository;

import java.util.Date;
import java.util.List;

public class ReservationViewModel extends ViewModel {

    private final IReservationRepository repository;

    // Liste affichée à l'écran
    private final MediatorLiveData<Resource<List<Reservation>>> reservations = new MediatorLiveData<>();
    // Résultat de la dernière action (réserver, confirmer, annuler...)
    private final MediatorLiveData<Resource<Reservation>> action = new MediatorLiveData<>();

    private LiveData<Resource<List<Reservation>>> sourceListe;
    private int dernierClient = -1;   // -1 = on affiche toutes les réservations (agent)

    public ReservationViewModel(IReservationRepository repository) {
        this.repository = repository;
    }

    public LiveData<Resource<List<Reservation>>> getReservations() { return reservations; }
    public LiveData<Resource<Reservation>> getAction() { return action; }

    // ---------- Chargement ----------
    public void chargerMesReservations(int idClient) {
        dernierClient = idClient;
        charger(repository.getParClient(idClient));
    }

    public void chargerToutes() {
        dernierClient = -1;
        charger(repository.getToutes());
    }

    // ---------- Actions du client ----------
    public void reserver(int idClient, int idVoiture, Date debut, Date fin) {
        Reservation r = new Reservation();
        r.setIdClient(idClient);
        r.setIdVoiture(idVoiture);
        r.setDateDebut(debut);
        r.setDateFin(fin);
        lancer(repository.creer(r), () -> chargerMesReservations(idClient));
    }

    public void modifierDates(int id, Date debut, Date fin) {
        lancer(repository.modifierDates(id, debut, fin), this::recharger);
    }

    public void annuler(int id) {
        lancer(repository.changerStatut(id, StatutReservation.ANNULEE), this::recharger);
    }

    // ---------- Actions de l'agent ----------
    public void confirmer(int id) {
        lancer(repository.changerStatut(id, StatutReservation.CONFIRMEE), this::recharger);
    }

    public void refuser(int id) {
        // Un refus met la réservation au statut ANNULEE
        lancer(repository.changerStatut(id, StatutReservation.ANNULEE), this::recharger);
    }

    public void enregistrerDepart(int id) {
        lancer(repository.changerStatut(id, StatutReservation.EN_COURS), this::recharger);
    }

    public void enregistrerRetour(int id) {
        lancer(repository.changerStatut(id, StatutReservation.TERMINEE), this::recharger);
    }

    // ---------- Interne ----------
    private void recharger() {
        if (dernierClient >= 0) chargerMesReservations(dernierClient);
        else chargerToutes();
    }

    private void charger(LiveData<Resource<List<Reservation>>> source) {
        if (sourceListe != null) reservations.removeSource(sourceListe);
        sourceListe = source;
        reservations.addSource(source, reservations::setValue);
    }

    private void lancer(LiveData<Resource<Reservation>> source, Runnable siSucces) {
        action.addSource(source, res -> {
            action.setValue(res);
            if (res.getStatus() != Status.LOADING) {
                action.removeSource(source);
                if (res.getStatus() == Status.SUCCESS) siSucces.run();
            }
        });
    }
}

