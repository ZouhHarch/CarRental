package com.example.carrental.view.admin;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.carrental.R;
import com.example.carrental.data.Status;
import com.example.carrental.model.Statistiques;
import com.example.carrental.model.StatutReservation;
import com.example.carrental.viewmodel.StatistiqueViewModel;
import com.example.carrental.viewmodel.ViewModelFactory;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatistiquesFragment extends Fragment {

    private TextView tvTotal, tvEnAttente, tvClients, tvDispo;
    private TextView tvTaux, tvOccupationDetail, tvRevenu, tvTopVide;
    private CircularProgressIndicator indicateurTaux;
    private LinearLayout llStatuts, llTop;
    private BarChartView chartMois;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle b) {
        return inflater.inflate(R.layout.fragment_statistiques, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        tvTotal = view.findViewById(R.id.tvTotal);
        tvEnAttente = view.findViewById(R.id.tvEnAttente);
        tvClients = view.findViewById(R.id.tvClients);
        tvDispo = view.findViewById(R.id.tvDispo);
        tvTaux = view.findViewById(R.id.tvTaux);
        tvOccupationDetail = view.findViewById(R.id.tvOccupationDetail);
        tvRevenu = view.findViewById(R.id.tvRevenu);
        tvTopVide = view.findViewById(R.id.tvTopVide);
        indicateurTaux = view.findViewById(R.id.indicateurTaux);
        llStatuts = view.findViewById(R.id.llStatuts);
        llTop = view.findViewById(R.id.llTop);
        chartMois = view.findViewById(R.id.chartMois);

        // Couleurs du graphique : celles du thème de l'application
        chartMois.setBarColor(MaterialColors.getColor(view, androidx.appcompat.R.attr.colorPrimary));
        chartMois.setTextColor(MaterialColors.getColor(view, com.google.android.material.R.attr.colorOnSurface));

        StatistiqueViewModel vm = new ViewModelProvider(this, new ViewModelFactory(requireContext()))
                .get(StatistiqueViewModel.class);

        vm.getStatistiques().observe(getViewLifecycleOwner(), res -> {
            if (res.getStatus() == Status.SUCCESS) {
                afficher(res.getData());
            } else if (res.getStatus() == Status.ERROR) {
                Toast.makeText(requireContext(), res.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        vm.chargerStatistiques();
    }

    private void afficher(Statistiques s) {
        // Chiffres clés
        tvTotal.setText(String.valueOf(s.getNbTotalReservations()));
        tvEnAttente.setText(String.valueOf(s.getNbEnAttente()));
        tvClients.setText(String.valueOf(s.getNbClients()));
        tvDispo.setText(String.valueOf(s.getNbVoituresDisponibles()));

        // Taux d'occupation
        tvTaux.setText(String.format(Locale.FRANCE, "%.0f %%", s.getTauxOccupation()));
        indicateurTaux.setProgressCompat((int) Math.round(s.getTauxOccupation()), true);
        tvOccupationDetail.setText(s.getNbVoituresLouees() + " voiture(s) louée(s) sur " + s.getNbVoituresTotal());
        tvRevenu.setText(String.format(Locale.FRANCE, "Revenu estimé : %,.0f DH", s.getRevenuEstime()));

        // Réservations par statut
        llStatuts.removeAllViews();
        int max = 1;
        for (int n : s.getParStatut().values()) max = Math.max(max, n);
        for (Map.Entry<StatutReservation, Integer> e : s.getParStatut().entrySet()) {
            ajouterLigne(llStatuts, libelle(e.getKey()), e.getValue(), max, couleur(e.getKey()));
        }

        // Réservations des 6 derniers mois
        chartMois.setData(s.getMoisLabels(), s.getMoisValeurs());

        // Top des voitures les plus louées
        llTop.removeAllViews();
        List<String> noms = s.getTopVoitures();
        List<Integer> nombres = s.getTopVoituresNb();
        tvTopVide.setVisibility(noms.isEmpty() ? View.VISIBLE : View.GONE);
        int maxTop = 1;
        for (int n : nombres) maxTop = Math.max(maxTop, n);
        int couleurPrincipale = MaterialColors.getColor(llTop, androidx.appcompat.R.attr.colorPrimary);
        for (int i = 0; i < noms.size(); i++) {
            ajouterLigne(llTop, (i + 1) + ". " + noms.get(i), nombres.get(i), maxTop, couleurPrincipale);
        }
    }

    /** Ajoute une ligne "libellé + barre de progression + valeur". */
    private void ajouterLigne(LinearLayout conteneur, String libelle, int valeur, int max, int couleur) {
        View ligne = LayoutInflater.from(requireContext()).inflate(R.layout.item_stat_barre, conteneur, false);
        ((TextView) ligne.findViewById(R.id.tvLabel)).setText(libelle);
        ((TextView) ligne.findViewById(R.id.tvValeur)).setText(String.valueOf(valeur));
        LinearProgressIndicator barre = ligne.findViewById(R.id.pb);
        barre.setMax(max);
        barre.setIndicatorColor(couleur);
        barre.setProgressCompat(valeur, true);
        conteneur.addView(ligne);
    }

    private String libelle(StatutReservation s) {
        switch (s) {
            case EN_ATTENTE: return "En attente";
            case CONFIRMEE:  return "Confirmées";
            case EN_COURS:   return "En cours";
            case TERMINEE:   return "Terminées";
            default:         return "Annulées";
        }
    }

    private int couleur(StatutReservation s) {
        switch (s) {
            case EN_ATTENTE: return Color.parseColor("#F9A825");
            case CONFIRMEE:  return Color.parseColor("#2E7D32");
            case EN_COURS:   return Color.parseColor("#1565C0");
            case TERMINEE:   return Color.parseColor("#616161");
            default:         return Color.parseColor("#C62828");
        }
    }
}