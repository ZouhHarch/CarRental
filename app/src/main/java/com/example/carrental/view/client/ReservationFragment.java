package com.example.carrental.view.client;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.carrental.R;
import com.example.carrental.data.SessionManager;
import com.example.carrental.data.Status;
import com.example.carrental.model.Reservation;
import com.example.carrental.util.DateHelper;
import com.example.carrental.viewmodel.ReservationViewModel;
import com.example.carrental.viewmodel.ViewModelFactory;

import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Formulaire de réservation. Arguments attendus (envoyés par DetailVoitureFragment) :
 * "idVoiture" (int), "prixParJour" (double), "libelleVoiture" (String)
 */
public class ReservationFragment extends Fragment {

    private ReservationViewModel viewModel;
    private Date debut, fin;
    private int idVoiture;
    private double prixParJour;
    private Button btnDebut, btnFin, btnReserver;
    private TextView tvRecap;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle b) {
        return inflater.inflate(R.layout.fragment_reservation, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle args = requireArguments();
        idVoiture = args.getInt("idVoiture");
        prixParJour = args.getDouble("prixParJour");

        ((TextView) view.findViewById(R.id.tvVoiture)).setText(args.getString("libelleVoiture"));
        btnDebut = view.findViewById(R.id.btnDebut);
        btnFin = view.findViewById(R.id.btnFin);
        btnReserver = view.findViewById(R.id.btnReserver);
        tvRecap = view.findViewById(R.id.tvRecap);

        viewModel = new ViewModelProvider(requireActivity(), new ViewModelFactory(requireContext()))
                .get(ReservationViewModel.class);
        int idClient = new SessionManager(requireContext()).getId();

        btnDebut.setOnClickListener(v -> choisirDate(true));
        btnFin.setOnClickListener(v -> choisirDate(false));
        btnReserver.setOnClickListener(v -> {
            if (idClient < 0) {
                Toast.makeText(requireContext(), "Session expirée, reconnectez-vous.", Toast.LENGTH_LONG).show();
                return;
            }
            if (debut == null || fin == null) {
                Toast.makeText(requireContext(), "Choisissez les deux dates.", Toast.LENGTH_SHORT).show();
                return;
            }
            viewModel.reserver(idClient, idVoiture, debut, fin);
        });

        viewModel.getAction().observe(getViewLifecycleOwner(), res -> {
            btnReserver.setEnabled(res.getStatus() != Status.LOADING);
            if (res.getStatus() == Status.ERROR) {
                Toast.makeText(requireContext(), res.getMessage(), Toast.LENGTH_LONG).show();
            } else if (res.getStatus() == Status.SUCCESS) {
                Toast.makeText(requireContext(), "Demande envoyée. Elle sera validée par l'agence.", Toast.LENGTH_LONG).show();
                requireActivity().getOnBackPressedDispatcher().onBackPressed();
            }
        });
    }

    private void choisirDate(boolean estDebut) {
        Calendar c = Calendar.getInstance();
        DatePickerDialog d = new DatePickerDialog(requireContext(), (v, y, m, j) -> {
            Date date = DateHelper.jour(y, m, j);
            if (estDebut) { debut = date; btnDebut.setText("Début : " + DateHelper.formater(date)); }
            else          { fin = date;   btnFin.setText("Fin : " + DateHelper.formater(date)); }
            mettreAJourRecap();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        d.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        d.show();
    }

    private void mettreAJourRecap() {
        if (debut != null && fin != null && fin.after(debut)) {
            Reservation tmp = new Reservation();
            tmp.setDateDebut(debut);
            tmp.setDateFin(fin);
            tvRecap.setText(String.format(Locale.FRANCE, "%d jour(s) x %.2f DH = %.2f DH (indicatif, à régler à l'agence)",
                    tmp.calculerDuree(), prixParJour, tmp.calculerPrixTotal(prixParJour)));
        } else {
            tvRecap.setText("Choisissez des dates valides (la fin doit être après le début).");
        }
    }
}

