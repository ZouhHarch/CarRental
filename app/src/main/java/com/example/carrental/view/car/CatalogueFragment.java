package com.example.carrental.view.car;



import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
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
import com.example.carrental.model.Boite;
import com.example.carrental.model.Carburant;
import com.example.carrental.model.Categorie;
import com.example.carrental.model.CriteresRecherche;
import com.example.carrental.model.Voiture;
import com.example.carrental.viewmodel.VoitureViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Catalogue des voitures avec recherche instantanée et filtres. */
public class CatalogueFragment extends Fragment {

    private VoitureViewModel viewModel;
    private VoitureAdapter adapter;

    private RecyclerView rvVoitures;
    private TextView tvVide;
    private ProgressBar progress;
    private EditText etRecherche;
    private CheckBox cbDisponibles;

    private List<Categorie> categories = new ArrayList<>();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable rechercheEnAttente;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_catalogue, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vue, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(VoitureViewModel.class);

        rvVoitures = vue.findViewById(R.id.rv_voitures);
        tvVide = vue.findViewById(R.id.tv_vide);
        progress = vue.findViewById(R.id.progress);
        etRecherche = vue.findViewById(R.id.et_recherche);
        cbDisponibles = vue.findViewById(R.id.cb_disponibles);
        View btnFiltres = vue.findViewById(R.id.btn_filtres);

        adapter = new VoitureAdapter(false,
                voiture -> ((CarActivity) requireActivity()).afficherDetail(voiture.getId()), null);
        rvVoitures.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvVoitures.setAdapter(adapter);

        // Restaure l'état des critères (utile au retour depuis l'écran de détail)
        CriteresRecherche criteres = viewModel.getCriteres();
        etRecherche.setText(criteres.getTexte());
        cbDisponibles.setChecked(criteres.isDisponiblesSeulement());

        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Attend 300 ms après la dernière frappe avant de lancer la recherche
                if (rechercheEnAttente != null) handler.removeCallbacks(rechercheEnAttente);
                final String texte = s.toString().trim();
                rechercheEnAttente = () -> {
                    viewModel.getCriteres().setTexte(texte);
                    viewModel.chargerVoitures();
                };
                handler.postDelayed(rechercheEnAttente, 300);
            }
        });

        cbDisponibles.setOnCheckedChangeListener((bouton, coche) -> {
            viewModel.getCriteres().setDisponiblesSeulement(coche);
            viewModel.chargerVoitures();
        });

        btnFiltres.setOnClickListener(v -> afficherFiltres());

        viewModel.getVoitures().observe(getViewLifecycleOwner(), resultat -> {
            if (resultat == null) return;
            progress.setVisibility(resultat.getStatus() == Status.LOADING ? View.VISIBLE : View.GONE);
            if (resultat.getStatus() == Status.SUCCESS) {
                List<Voiture> liste = resultat.getData();
                adapter.submitList(liste);
                tvVide.setVisibility(liste == null || liste.isEmpty() ? View.VISIBLE : View.GONE);
            } else if (resultat.getStatus() == Status.ERROR) {
                Toast.makeText(requireContext(), resultat.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getCategories().observe(getViewLifecycleOwner(), resultat -> {
            if (resultat != null && resultat.getStatus() == Status.SUCCESS && resultat.getData() != null) {
                categories = resultat.getData();
            }
        });

        viewModel.chargerCategories();
        viewModel.chargerVoitures();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (rechercheEnAttente != null) handler.removeCallbacks(rechercheEnAttente);
    }

    // ---------------------------------------------------------------------
    // Filtres
    // ---------------------------------------------------------------------

    private void afficherFiltres() {
        View vue = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_filtres, null);
        Spinner spCategorie = vue.findViewById(R.id.sp_filtre_categorie);
        Spinner spCarburant = vue.findViewById(R.id.sp_filtre_carburant);
        Spinner spBoite = vue.findViewById(R.id.sp_filtre_boite);
        EditText etPrixMax = vue.findViewById(R.id.et_prix_max);
        EditText etPlacesMin = vue.findViewById(R.id.et_places_min);

        spCategorie.setAdapter(UiUtils.adapter(requireContext(), categories, "Toutes les catégories"));
        spCarburant.setAdapter(UiUtils.adapter(requireContext(), Arrays.asList(Carburant.values()), "Tous les carburants"));
        spBoite.setAdapter(UiUtils.adapter(requireContext(), Arrays.asList(Boite.values()), "Toutes les boîtes"));

        // Pré-sélection selon les critères actuels
        CriteresRecherche c = viewModel.getCriteres();
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == c.getCategorieId()) spCategorie.setSelection(i + 1);
        }
        if (c.getCarburant() != null) spCarburant.setSelection(c.getCarburant().ordinal() + 1);
        if (c.getBoite() != null) spBoite.setSelection(c.getBoite().ordinal() + 1);
        if (c.getPrixMax() > 0) etPrixMax.setText(String.valueOf((int) c.getPrixMax()));
        if (c.getNbPlacesMin() > 0) etPlacesMin.setText(String.valueOf(c.getNbPlacesMin()));

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Filtres")
                .setView(vue)
                .setPositiveButton("Appliquer", (d, which) -> {
                    Object selCat = spCategorie.getSelectedItem();
                    Object selCarb = spCarburant.getSelectedItem();
                    Object selBoite = spBoite.getSelectedItem();
                    c.setCategorieId(selCat instanceof Categorie ? ((Categorie) selCat).getId() : 0);
                    c.setCarburant(selCarb instanceof Carburant ? (Carburant) selCarb : null);
                    c.setBoite(selBoite instanceof Boite ? (Boite) selBoite : null);
                    c.setPrixMax(UiUtils.lireDouble(etPrixMax.getText().toString()));
                    c.setNbPlacesMin(UiUtils.lireEntier(etPlacesMin.getText().toString()));
                    viewModel.chargerVoitures();
                })
                .setNeutralButton("Réinitialiser", (d, which) -> {
                    viewModel.reinitialiserCriteres();
                    etRecherche.setText("");
                    cbDisponibles.setChecked(false);
                    viewModel.chargerVoitures();
                })
                .setNegativeButton("Annuler", null)
                .create();
        dialog.show();
    }
}
