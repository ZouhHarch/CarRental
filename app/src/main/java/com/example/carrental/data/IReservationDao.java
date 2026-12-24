package com.example.carrental.data;


import com.example.carrental.model.Reservation;
import com.example.carrental.model.StatutReservation;

import java.util.Date;
import java.util.List;

public interface IReservationDao {
    long inserer(Reservation r);
    List<Reservation> getTout();
    List<Reservation> getParClient(int idClient);
    Reservation getParId(int id);
    int changerStatut(int id, StatutReservation s);
    int modifierDates(int id, Date debut, Date fin, double prixTotal);
    /** true si aucune réservation active ne chevauche [debut, fin[ (idReservationExclue = 0 pour une création). */
    boolean estVoitureLibre(int idVoiture, Date debut, Date fin, int idReservationExclue);
    /** Prix par jour lu dans la table voiture, ou -1 si la voiture n'existe pas. */
    double getPrixParJour(int idVoiture);
}