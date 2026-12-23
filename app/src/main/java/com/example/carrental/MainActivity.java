package com.example.carrental;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.example.carrental.data.Status;
import com.example.carrental.view.auth.AuthActivity;
import com.example.carrental.view.car.CarActivity;
import com.example.carrental.viewmodel.AuthViewModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

/** Écran de connexion. */
public class MainActivity extends AppCompatActivity {

    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Icônes claires, car la barre de titre est sombre
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets marges = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(marges.left, marges.top, marges.right, marges.bottom);
            return insets;
        });

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        findViewById(R.id.btn_connexion).setOnClickListener(v -> seConnecter());
        findViewById(R.id.btn_visiteur).setOnClickListener(
                v -> ouvrirVoitures(CarActivity.ROLE_VISITEUR));
        findViewById(R.id.btn_inscription).setOnClickListener(
                v -> startActivity(new Intent(this, AuthActivity.class)));

        authViewModel.getUtilisateur().observe(this, r -> {
            findViewById(R.id.btn_connexion).setEnabled(r.getStatus() != Status.LOADING);
            if (r.getStatus() == Status.ERROR) {
                Toast.makeText(this, r.getMessage(), Toast.LENGTH_SHORT).show();
            } else if (r.getStatus() == Status.SUCCESS) {
                ouvrirVoitures(r.getData().getRole());
                finish();
            }
        });
    }

    private void seConnecter() {
        boolean emailOk = verifierRempli(R.id.til_email, R.id.et_email, "Saisissez votre e-mail");
        boolean motDePasseOk = verifierRempli(R.id.til_mot_de_passe, R.id.et_mot_de_passe,
                "Saisissez votre mot de passe");
        if (!emailOk || !motDePasseOk) {
            return;
        }
        TextInputEditText email = findViewById(R.id.et_email);
        TextInputEditText motDePasse = findViewById(R.id.et_mot_de_passe);
        authViewModel.seConnecter(
                email.getText().toString().trim().toLowerCase(Locale.ROOT),
                motDePasse.getText().toString());
    }

    private boolean verifierRempli(int idLayout, int idChamp, String erreur) {
        TextInputLayout layout = findViewById(idLayout);
        TextInputEditText champ = findViewById(idChamp);
        boolean rempli = champ.getText() != null && !champ.getText().toString().trim().isEmpty();
        layout.setError(rempli ? null : erreur);
        return rempli;
    }

    private void ouvrirVoitures(String role) {
        Intent intent = new Intent(this, CarActivity.class);
        if (role != null) {
            intent.putExtra(CarActivity.EXTRA_ROLE, role);
        }
        startActivity(intent);
    }
}