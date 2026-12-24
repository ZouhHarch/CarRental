package com.example.carrental.view.agent;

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
import com.example.carrental.data.Status;
import com.example.carrental.model.Reservation;
import com.example.carrental.view.ReservationAdapter;
import com.example.carrental.viewmodel.ReservationViewModel;
import com.example.carrental.viewmodel.ViewModelFactory;

public class GestionReservationsFragment extends Fragment {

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

        adapter = new ReservationAdapter(true, this::afficherActions);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        viewModel = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireContext()))
                .get(ReservationViewModel.class);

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
            } else if (res.getStatus() == Status.SUCCESS) {
                Toast.makeText(requireContext(), "Réservation mise à jour.", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.chargerToutes();
    }

    /** Les actions proposées dépendent du statut actuel de la réservation. */
    private void afficherActions(Reservation r) {
        String[] options;
        switch (r.getStatut()) {
            case EN_ATTENTE: options = new String[]{"Confirmer", "Refuser"}; break;
            case CONFIRMEE:  options = new String[]{"Enregistrer le départ", "Annuler"}; break;
            case EN_COURS:   options = new String[]{"Enregistrer le retour"}; break;
            default:
                Toast.makeText(requireContext(), "Aucune action possible.", Toast.LENGTH_SHORT).show();
                return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(r.getLibelleVoiture() + " - " + r.getNomClient())
                .setItems(options, (d, i) -> {
                    switch (options[i]) {
                        case "Confirmer":              viewModel.confirmer(r.getId()); break;
                        case "Refuser":                viewModel.refuser(r.getId()); break;
                        case "Enregistrer le départ":  viewModel.enregistrerDepart(r.getId()); break;
                        case "Enregistrer le retour":  viewModel.enregistrerRetour(r.getId()); break;
                        default:                       viewModel.annuler(r.getId());
                    }
                })
                .show();
    }
}

