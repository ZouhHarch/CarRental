package com.example.carrental.view.client;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carrental.R;
import com.example.carrental.data.SessionManager;
import com.example.carrental.data.Status;
import com.example.carrental.model.Reservation;
import com.example.carrental.model.StatutReservation;
import com.example.carrental.util.DateHelper;
import com.example.carrental.view.ReservationAdapter;
import com.example.carrental.viewmodel.ReservationViewModel;
import com.example.carrental.viewmodel.ViewModelFactory;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class MesReservationsFragment extends Fragment {

    private ReservationViewModel viewModel;
    private ReservationAdapter adapter;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle b) {
        return inflater.inflate(R.layout.fragment_liste_reservations, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        RecyclerView rv = view.findViewById(R.id.rvReservations);
        ProgressBar progress = view.findViewById(R.id.progressBar);
        TextView tvVide = view.findViewById(R.id.tvVide);

        adapter = new ReservationAdapter(false, this::afficherActions);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireContext()))
                .get(ReservationViewModel.class);

        int idClient = new SessionManager(requireContext()).getId();
        if (idClient < 0) {
            Toast.makeText(requireContext(), "Session expirée, reconnectez-vous.", Toast.LENGTH_LONG).show();
            return;
        }

        viewModel.getReservations().observe(getViewLifecycleOwner(), res -> {
            progress.setVisibility(res.getStatus() == Status.LOADING ? View.VISIBLE : View.GONE);
            if (res.getStatus() == Status.SUCCESS) {
                adapter.submitList(res.getData());
                tvVide.setVisibility(res.getData().isEmpty() ? View.VISIBLE : View.GONE);
            } else if (res.getStatus() == Status.ERROR) {
                Toast.makeText(requireContext(), res.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getAction().observe(getViewLifecycleOwner(), res -> {
            if (res.getStatus() == Status.ERROR) {
                Toast.makeText(requireContext(), res.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        viewModel.chargerMesReservations(idClient);
    }

    private void afficherActions(Reservation r) {
        List<String> options = new ArrayList<>();
        if (r.getStatut() == StatutReservation.EN_ATTENTE) options.add("Modifier les dates");
        if (r.getStatut() == StatutReservation.EN_ATTENTE || r.getStatut() == StatutReservation.CONFIRMEE)
            options.add("Annuler la réservation");

        if (options.isEmpty()) {
            Toast.makeText(requireContext(), "Aucune action possible pour cette réservation.", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(r.getLibelleVoiture())
                .setItems(options.toArray(new String[0]), (d, i) -> {
                    if (options.get(i).startsWith("Annuler")) confirmerAnnulation(r);
                    else choisirNouvellesDates(r);
                })
                .show();
    }

    private void confirmerAnnulation(Reservation r) {
        new AlertDialog.Builder(requireContext())
                .setMessage("Voulez-vous vraiment annuler cette réservation ?")
                .setPositiveButton("Oui, annuler", (d, w) -> viewModel.annuler(r.getId()))
                .setNegativeButton("Non", null)
                .show();
    }

    private void choisirNouvellesDates(Reservation r) {
        Calendar cd = Calendar.getInstance();
        cd.setTime(r.getDateDebut());
        new DatePickerDialog(requireContext(), (v1, y1, m1, j1) -> {
            Date nouveauDebut = DateHelper.jour(y1, m1, j1);
            Calendar cf = Calendar.getInstance();
            cf.setTime(r.getDateFin());
            Toast.makeText(requireContext(), "Choisissez maintenant la date de fin.", Toast.LENGTH_SHORT).show();
            new DatePickerDialog(requireContext(), (v2, y2, m2, j2) ->
                    viewModel.modifierDates(r.getId(), nouveauDebut, DateHelper.jour(y2, m2, j2)),
                    cf.get(Calendar.YEAR), cf.get(Calendar.MONTH), cf.get(Calendar.DAY_OF_MONTH)).show();
        }, cd.get(Calendar.YEAR), cd.get(Calendar.MONTH), cd.get(Calendar.DAY_OF_MONTH)).show();
    }
}



