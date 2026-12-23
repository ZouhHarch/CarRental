package com.example.carrental.view.car;


import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carrental.R;
import com.example.carrental.data.Resource;
import com.example.carrental.data.Status;
import com.example.carrental.model.Boite;
import com.example.carrental.model.Carburant;
import com.example.carrental.model.Categorie;
import com.example.carrental.model.StatutVoiture;
import com.example.carrental.model.Voiture;
import com.example.carrental.viewmodel.VoitureViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Espace de l'agent : ajouter, modifier, supprimer des voitures, changer leur statut, gérer les catégories. */
public class GestionVoituresFragment extends Fragment {

    private VoitureViewModel viewModel;
    private VoitureAdapter adapter;

    private TextView tvVide;
    private ProgressBar progress;
    private EditText etRecherche;

    private List<Categorie> categories = new ArrayList<>();

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable rechercheEnAttente;

    // --- État du formulaire d'ajout / modification ---
    private final List<String> photosForm = new ArrayList<>();
    private TextView tvPhotosForm;
    private ImageView imgApercuForm;
    private ActivityResultLauncher<String[]> selecteurPhoto;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Sélecteur de photo de la galerie (doit être enregistré avant que le fragment démarre)
        selecteurPhoto = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri == null) return;
            try {
                // Garde l'accès à l'image après le redémarrage de l'application
                requireContext().getContentResolver()
                        .takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignore) {
                // Certaines sources ne permettent pas la permission persistante
            }
            photosForm.add(uri.toString());
            majApercuPhotos();
        });
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_gestion_voitures, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vue, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(VoitureViewModel.class);

        RecyclerView rvVoitures = vue.findViewById(R.id.rv_voitures);
        tvVide = vue.findViewById(R.id.tv_vide);
        progress = vue.findViewById(R.id.progress);
        etRecherche = vue.findViewById(R.id.et_recherche);
        Button btnCategories = vue.findViewById(R.id.btn_categories);
        FloatingActionButton fab = vue.findViewById(R.id.fab_ajouter);

        adapter = new VoitureAdapter(true,
                voiture -> ((CarActivity) requireActivity()).afficherDetail(voiture.getId()),
                new VoitureAdapter.ActionListener() {
                    @Override
                    public void onModifier(Voiture voiture) {
                        afficherFormulaire(voiture);
                    }

                    @Override
                    public void onChangerStatut(Voiture voiture) {
                        afficherChoixStatut(voiture);
                    }

                    @Override
                    public void onSupprimer(Voiture voiture) {
                        confirmerSuppression(voiture);
                    }
                });
        rvVoitures.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvVoitures.setAdapter(adapter);

        etRecherche.setText(viewModel.getCriteres().getTexte());
        etRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (rechercheEnAttente != null) handler.removeCallbacks(rechercheEnAttente);
                final String texte = s.toString().trim();
                rechercheEnAttente = () -> {
                    viewModel.getCriteres().setTexte(texte);
                    viewModel.chargerVoitures();
                };
                handler.postDelayed(rechercheEnAttente, 300);
            }
        });

        fab.setOnClickListener(v -> afficherFormulaire(null));
        btnCategories.setOnClickListener(v -> afficherGestionCategories());

        // --- Observateurs ---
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

        viewModel.getOperation().observe(getViewLifecycleOwner(), resultat -> {
            if (resultat == null || resultat.getStatus() == Status.LOADING) return;
            String message = resultat.getStatus() == Status.SUCCESS ? resultat.getData() : resultat.getMessage();
            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            viewModel.operationTerminee();
        });

        viewModel.chargerCategories();
        viewModel.chargerVoitures();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (rechercheEnAttente != null) handler.removeCallbacks(rechercheEnAttente);
        tvPhotosForm = null;
        imgApercuForm = null;
    }

    // =====================================================================
    // Formulaire d'ajout / modification d'une voiture
    // =====================================================================

    private void afficherFormulaire(@Nullable Voiture existante) {
        View vue = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_voiture_form, null);

        EditText etMarque = vue.findViewById(R.id.et_marque);
        EditText etModele = vue.findViewById(R.id.et_modele);
        EditText etAnnee = vue.findViewById(R.id.et_annee);
        EditText etImmat = vue.findViewById(R.id.et_immatriculation);
        EditText etPlaces = vue.findViewById(R.id.et_places);
        EditText etPrix = vue.findViewById(R.id.et_prix);
        Spinner spCategorie = vue.findViewById(R.id.sp_categorie);
        Spinner spCarburant = vue.findViewById(R.id.sp_carburant);
        Spinner spBoite = vue.findViewById(R.id.sp_boite);
        Spinner spStatut = vue.findViewById(R.id.sp_statut);
        Button btnAjouterPhoto = vue.findViewById(R.id.btn_ajouter_photo);
        Button btnEffacerPhotos = vue.findViewById(R.id.btn_effacer_photos);
        tvPhotosForm = vue.findViewById(R.id.tv_photos_info);
        imgApercuForm = vue.findViewById(R.id.img_apercu);

        spCategorie.setAdapter(UiUtils.adapter(requireContext(), categories, null));
        spCarburant.setAdapter(UiUtils.adapter(requireContext(), Arrays.asList(Carburant.values()), null));
        spBoite.setAdapter(UiUtils.adapter(requireContext(), Arrays.asList(Boite.values()), null));
        spStatut.setAdapter(UiUtils.adapter(requireContext(), Arrays.asList(StatutVoiture.values()), null));

        photosForm.clear();
        if (existante != null) {
            etMarque.setText(existante.getMarque());
            etModele.setText(existante.getModele());
            etAnnee.setText(String.valueOf(existante.getAnnee()));
            etImmat.setText(existante.getImmatriculation());
            etPlaces.setText(String.valueOf(existante.getNbPlaces()));
            etPrix.setText(String.valueOf(existante.getPrixParJour()));
            spCarburant.setSelection(existante.getCarburant().ordinal());
            spBoite.setSelection(existante.getBoite().ordinal());
            spStatut.setSelection(existante.getStatut().ordinal());
            if (existante.getCategorie() != null) {
                for (int i = 0; i < categories.size(); i++) {
                    if (categories.get(i).getId() == existante.getCategorie().getId()) {
                        spCategorie.setSelection(i);
                    }
                }
            }
            photosForm.addAll(existante.getPhotos());
        }
        majApercuPhotos();

        btnAjouterPhoto.setOnClickListener(v -> selecteurPhoto.launch(new String[]{"image/*"}));
        btnEffacerPhotos.setOnClickListener(v -> {
            photosForm.clear();
            majApercuPhotos();
        });

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(existante == null ? "Ajouter une voiture" : "Modifier la voiture")
                .setView(vue)
                .setPositiveButton("Enregistrer", null)   // listener défini plus bas pour ne pas fermer si erreur
                .setNegativeButton("Annuler", null)
                .create();
        dialog.setOnDismissListener(d -> {
            tvPhotosForm = null;
            imgApercuForm = null;
        });
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String marque = etMarque.getText().toString().trim();
            String modele = etModele.getText().toString().trim();
            String immat = etImmat.getText().toString().trim();
            String anneeTxt = etAnnee.getText().toString().trim();
            String placesTxt = etPlaces.getText().toString().trim();
            String prixTxt = etPrix.getText().toString().trim();

            boolean valide = true;
            if (marque.isEmpty()) {
                etMarque.setError("Obligatoire");
                valide = false;
            }
            if (modele.isEmpty()) {
                etModele.setError("Obligatoire");
                valide = false;
            }
            if (immat.isEmpty()) {
                etImmat.setError("Obligatoire");
                valide = false;
            }
            if (anneeTxt.isEmpty()) {
                etAnnee.setError("Obligatoire");
                valide = false;
            }
            if (placesTxt.isEmpty()) {
                etPlaces.setError("Obligatoire");
                valide = false;
            }
            if (prixTxt.isEmpty()) {
                etPrix.setError("Obligatoire");
                valide = false;
            }
            if (!valide) return;

            Voiture voiture = new Voiture();
            if (existante != null) voiture.setId(existante.getId());
            voiture.setMarque(marque);
            voiture.setModele(modele);
            voiture.setImmatriculation(immat);
            voiture.setAnnee(UiUtils.lireEntier(anneeTxt));
            voiture.setNbPlaces(UiUtils.lireEntier(placesTxt));
            voiture.setPrixParJour(UiUtils.lireDouble(prixTxt));
            voiture.setCarburant((Carburant) spCarburant.getSelectedItem());
            voiture.setBoite((Boite) spBoite.getSelectedItem());
            voiture.setStatut((StatutVoiture) spStatut.getSelectedItem());
            voiture.setCategorie((Categorie) spCategorie.getSelectedItem());   // peut être null
            voiture.setPhotos(new ArrayList<>(photosForm));

            if (existante == null) {
                viewModel.ajouter(voiture);
            } else {
                viewModel.modifier(voiture);
            }
            dialog.dismiss();
        });
    }

    private void majApercuPhotos() {
        if (tvPhotosForm != null) {
            tvPhotosForm.setText(photosForm.size() + " photo(s)");
        }
        if (imgApercuForm != null) {
            UiUtils.chargerImage(imgApercuForm, photosForm.isEmpty() ? null : photosForm.get(0));
        }
    }

    // =====================================================================
    // Statut et suppression
    // =====================================================================

    private void afficherChoixStatut(Voiture voiture) {
        StatutVoiture[] valeurs = StatutVoiture.values();
        String[] libelles = new String[valeurs.length];
        for (int i = 0; i < valeurs.length; i++) libelles[i] = valeurs[i].getLibelle();

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Statut de " + voiture.getTitre())
                .setSingleChoiceItems(libelles, voiture.getStatut().ordinal(), (dialog, which) -> {
                    viewModel.changerStatut(voiture.getId(), valeurs[which]);
                    dialog.dismiss();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void confirmerSuppression(Voiture voiture) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Supprimer la voiture")
                .setMessage("Voulez-vous vraiment supprimer " + voiture.getTitre() + " ("
                        + voiture.getImmatriculation() + ") ?")
                .setPositiveButton("Supprimer", (d, w) -> viewModel.supprimer(voiture.getId()))
                .setNegativeButton("Annuler", null)
                .show();
    }

    // =====================================================================
    // Gestion des catégories
    // =====================================================================

    private void afficherGestionCategories() {
        ListView liste = new ListView(requireContext());
        ArrayAdapter<Categorie> adapterCategories = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_list_item_1, new ArrayList<>(categories));
        liste.setAdapter(adapterCategories);

        // Met à jour la liste affichée quand les catégories changent
        Observer<Resource<List<Categorie>>> observateur = resultat -> {
            if (resultat != null && resultat.getStatus() == Status.SUCCESS && resultat.getData() != null) {
                adapterCategories.clear();
                adapterCategories.addAll(resultat.getData());
                adapterCategories.notifyDataSetChanged();
            }
        };
        viewModel.getCategories().observe(getViewLifecycleOwner(), observateur);

        liste.setOnItemClickListener((parent, view, position, id) ->
                afficherOptionsCategorie(adapterCategories.getItem(position)));

        AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Catégories (touchez pour modifier)")
                .setView(liste)
                .setPositiveButton("Fermer", null)
                .setNeutralButton("Ajouter", null)
                .create();
        dialog.setOnDismissListener(d -> viewModel.getCategories().removeObserver(observateur));
        dialog.show();

        // Redéfini après show() pour que le bouton "Ajouter" ne ferme pas la fenêtre
        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> saisirNomCategorie(null));
    }

    private void afficherOptionsCategorie(@Nullable Categorie categorie) {
        if (categorie == null) return;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(categorie.getLibelle())
                .setItems(new String[]{"Renommer", "Supprimer"}, (dialog, which) -> {
                    if (which == 0) {
                        saisirNomCategorie(categorie);
                    } else {
                        viewModel.supprimerCategorie(categorie.getId());
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void saisirNomCategorie(@Nullable Categorie categorie) {
        EditText saisie = new EditText(requireContext());
        saisie.setHint("Nom de la catégorie");
        saisie.setSingleLine(true);
        if (categorie != null) saisie.setText(categorie.getLibelle());

        FrameLayout conteneur = new FrameLayout(requireContext());
        int marge = (int) (20 * getResources().getDisplayMetrics().density);
        conteneur.setPadding(marge, marge / 2, marge, 0);
        conteneur.addView(saisie);

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(categorie == null ? "Nouvelle catégorie" : "Renommer la catégorie")
                .setView(conteneur)
                .setPositiveButton("Enregistrer", (d, w) -> {
                    String nom = saisie.getText().toString().trim();
                    if (nom.isEmpty()) {
                        Toast.makeText(requireContext(), "Le nom est obligatoire.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (categorie == null) {
                        viewModel.ajouterCategorie(nom);
                    } else {
                        viewModel.modifierCategorie(new Categorie(categorie.getId(), nom));
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }
}
