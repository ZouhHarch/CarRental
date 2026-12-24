package com.example.carrental.repository;

import androidx.lifecycle.LiveData;

import com.example.carrental.data.Resource;
import com.example.carrental.model.Reservation;
import com.example.carrental.model.StatutReservation;

import java.util.Date;
import java.util.List;

public interface IReservationRepository {
    LiveData<Resource<Reservation>> creer(Reservation r);
    LiveData<Resource<List<Reservation>>> getParClient(int idClient);
    LiveData<Resource<List<Reservation>>> getToutes();
    LiveData<Resource<Reservation>> changerStatut(int id, StatutReservation s);
    LiveData<Resource<Reservation>> modifierDates(int id, Date debut, Date fin);
}
