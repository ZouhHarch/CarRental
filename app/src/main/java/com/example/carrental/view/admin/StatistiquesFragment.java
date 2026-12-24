package com.example.carrental.view.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.carrental.R;
import com.example.carrental.data.Status;
import com.example.carrental.model.Statistiques;
import com.example.carrental.viewmodel.StatistiqueViewModel;
import com.example.carrental.viewmodel.ViewModelFactory;

import java.util.Locale;

public class StatistiquesFragment extends Fragment {

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle b) {
        return inflater.inflate(R.layout.fragment_statistiques, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TextView tvTotal = view.findViewById(R.id.tvTotal);
        TextView tvEnAttente = view.findViewById(R.id.tvEnAttente);
        TextView tvDispo = view.findViewById(R.id.tvDispo);
        TextView tvClients = view.findViewById(R.id.tvClients);
        TextView tvTaux = view.findViewById(R.id.tvTaux);
        TextView tvPlusLouee = view.findViewById(R.id.tvPlusLouee);

        StatistiqueViewModel vm = new ViewModelProvider(this, new ViewModelFactory(requireContext()))
                .get(StatistiqueViewModel.class);

        vm.getStatistiques().observe(getViewLifecycleOwner(), res -> {
            if (res.getStatus() == Status.SUCCESS) {
                Statistiques s = res.getData();
                tvTotal.setText("Réservations au total : " + s.getNbTotalReservations());
                tvEnAttente.setText("Réservations en attente : " + s.getNbEnAttente());
                tvDispo.setText("Voitures disponibles : " + s.getNbVoituresDisponibles());
                tvClients.setText("Clients inscrits : " + s.getNbClients());
                tvTaux.setText(String.format(Locale.FRANCE, "Taux d'occupation : %.1f %%", s.getTauxOccupation()));
                tvPlusLouee.setText("Voiture la plus louée : " + s.getVoitureLaPlusLouee());
            } else if (res.getStatus() == Status.ERROR) {
                Toast.makeText(requireContext(), res.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        vm.chargerStatistiques();
    }
}

