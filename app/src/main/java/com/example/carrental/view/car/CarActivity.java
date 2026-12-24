package com.example.carrental.view.car;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;

import com.example.carrental.MainActivity;
import com.example.carrental.R;
import com.example.carrental.model.Voiture;
import com.example.carrental.view.admin.StatistiquesFragment;
import com.example.carrental.view.agent.GestionReservationsFragment;
import com.example.carrental.view.client.MesReservationsFragment;
import com.example.carrental.view.client.ProfilFragment;
import com.example.carrental.view.client.ReservationFragment;
import com.example.carrental.viewmodel.VoitureViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

/**
 * Activité hôte de l'application (une seule pour tous les rôles).
 * VISITEUR : catalogue + détail d'une voiture (pas de barre de navigation).
 * CLIENT   : catalogue + détail + réservation + "Mes réservations".
 * AGENT    : catalogue + gestion des véhicules + gestion des réservations.
 * ADMIN    : mêmes droits que l'agent + statistiques.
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

        if (ROLE_VISITEUR.equals(role)) {
            // Le visiteur n'a pas de barre de navigation
            navigation.setVisibility(View.GONE);
            if (savedInstanceState == null) {
                afficherCatalogue();
            }
        } else {
            configurerNavigation(navigation);

            if (savedInstanceState == null) {
                if (estAgent()) {
                    navigation.setSelectedItemId(R.id.nav_gestion);
                } else {
                    afficherCatalogue();
                }
            }
        }

        if (!ROLE_VISITEUR.equals(role)) {
            ajouterBoutonCompte();
        }
    }

    /** Affiche seulement les entrées du menu qui concernent le rôle connecté. */
    private void configurerNavigation(BottomNavigationView navigation) {
        Menu menu = navigation.getMenu();

        menu.findItem(R.id.nav_gestion).setVisible(estAgent());
        menu.findItem(R.id.nav_statistiques).setVisible(estAdmin());
        menu.findItem(R.id.nav_reservations)
                .setTitle(estPersonnel() ? "Réservations" : "Mes réservations");

        navigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_gestion) {
                afficherGestion();
            } else if (id == R.id.nav_reservations) {
                afficherReservations();
            } else if (id == R.id.nav_statistiques) {
                afficherStatistiques();
            } else {
                afficherCatalogue();
            }
            return true;
        });
    }

    // L'administrateur hérite des droits de l'agent
    public boolean estAgent() {
        return ROLE_AGENT.equals(role) || ROLE_ADMIN.equals(role);
    }

    public boolean estAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    /** Agent ou administrateur : les employés de l'agence. */
    public boolean estPersonnel() {
        return estAgent();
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

    // ===== Membre 3 : réservations et statistiques =====

    /** Client : ses propres réservations. Agent / admin : toutes les réservations. */
    public void afficherReservations() {
        vider();
        remplacer(estPersonnel() ? new GestionReservationsFragment() : new MesReservationsFragment(), false);
    }

    public void afficherStatistiques() {
        vider();
        remplacer(new StatistiquesFragment(), false);
    }

    /**
     * Point d'accès vers le module Réservation (bouton "Réserver" du détail d'une voiture).
     */
    public void ouvrirReservation(Voiture voiture) {
        if (ROLE_VISITEUR.equals(role)) {
            Toast.makeText(this, "Connectez-vous pour réserver une voiture.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, MainActivity.class));
            return;
        }
        if (!ROLE_CLIENT.equals(role)) {
            Toast.makeText(this, "Seul un client peut effectuer une réservation.", Toast.LENGTH_LONG).show();
            return;
        }

        Bundle args = new Bundle();
        args.putInt("idVoiture", voiture.getId());
        args.putDouble("prixParJour", voiture.getPrixParJour());
        args.putString("libelleVoiture", voiture.getTitre());

        ReservationFragment fragment = new ReservationFragment();
        fragment.setArguments(args);
        remplacer(fragment, true);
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