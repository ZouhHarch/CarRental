package com.example.carrental.view.car;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.example.carrental.R;
import com.example.carrental.model.Voiture;
import com.example.carrental.view.client.ProfilFragment;
import com.example.carrental.viewmodel.VoitureViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Activité hôte du module Voitures.
 * VISITEUR / CLIENT : catalogue + détail d'une voiture.
 * AGENT / ADMIN : catalogue + gestion des véhicules.
 */
public class CarActivity extends AppCompatActivity {

    public static final String EXTRA_ROLE = "role";
    public static final String ROLE_VISITEUR = "VISITEUR";
    public static final String ROLE_CLIENT = "CLIENT";
    public static final String ROLE_AGENT = "AGENT";
    public static final String ROLE_ADMIN = "ADMIN";

    private static final boolean MODE_TEST = false;

    private String role;
    private VoitureViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_car);

        // Évite que le contenu passe sous la barre de titre et la barre de navigation
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets marges = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(marges.left, marges.top, marges.right, marges.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        role = getIntent().getStringExtra(EXTRA_ROLE);
        if (role == null) {
            role = MODE_TEST ? ROLE_AGENT : ROLE_VISITEUR;
        }

        viewModel = new ViewModelProvider(this).get(VoitureViewModel.class);

        BottomNavigationView navigation = findViewById(R.id.bottom_navigation);

        if (estAgent()) {
            navigation.setOnItemSelectedListener(item -> {
                if (item.getItemId() == R.id.nav_gestion) {
                    afficherGestion();
                } else {
                    afficherCatalogue();
                }
                return true;
            });
            if (savedInstanceState == null) {
                navigation.setSelectedItemId(R.id.nav_gestion);
            }
        } else {
            navigation.setVisibility(View.GONE);
            if (savedInstanceState == null) {
                afficherCatalogue();
            }
        }

        if (!ROLE_VISITEUR.equals(role)) {
            ajouterBoutonCompte();
        }
    }

    // L'administrateur hérite des droits de l'agent
    public boolean estAgent() {
        return ROLE_AGENT.equals(role) || ROLE_ADMIN.equals(role);
    }

    public String getRole() {
        return role;
    }

    // Membre 1 : accès au profil
    private void ajouterBoutonCompte() {
        View bouton = findViewById(R.id.btn_mon_compte);
        bouton.setVisibility(View.VISIBLE);
        bouton.setOnClickListener(v -> {
            Fragment actuel = getSupportFragmentManager()
                    .findFragmentById(R.id.fragment_container);
            if (!(actuel instanceof ProfilFragment)) {
                remplacer(new ProfilFragment(), true);
            }
        });
    }

    // Navigation

    public void afficherCatalogue() {
        viewModel.reinitialiserCriteres();
        vider();
        remplacer(new CatalogueFragment(), false);
    }

    public void afficherGestion() {
        viewModel.reinitialiserCriteres();
        vider();
        remplacer(new GestionVoituresFragment(), false);
    }

    public void afficherDetail(int idVoiture) {
        remplacer(DetailVoitureFragment.newInstance(idVoiture), true);
    }

    /** Point d'accès vers le module Réservation. */
    public void ouvrirReservation(Voiture voiture) {
        Toast.makeText(this,
                "Réservation de " + voiture.getTitre()
                        + " : à relier au module Réservation (Membre 3).",
                Toast.LENGTH_LONG).show();
    }

    private void vider() {
        getSupportFragmentManager().popBackStackImmediate(
                null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
    }

    private void remplacer(Fragment fragment, boolean ajouterALaPile) {
        androidx.fragment.app.FragmentTransaction transaction =
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, fragment);
        if (ajouterALaPile) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
    }
}