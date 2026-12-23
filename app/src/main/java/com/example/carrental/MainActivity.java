package com.example.carrental;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.carrental.view.car.CarActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

/** Écran de connexion. */
public class MainActivity extends AppCompatActivity {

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

        findViewById(R.id.btn_connexion).setOnClickListener(v -> seConnecter());
        findViewById(R.id.btn_visiteur).setOnClickListener(
                v -> ouvrirVoitures(CarActivity.ROLE_VISITEUR));
    }

    private void seConnecter() {
        boolean emailOk = verifierRempli(R.id.til_email, R.id.et_email, "Saisissez votre e-mail");
        boolean motDePasseOk = verifierRempli(R.id.til_mot_de_passe, R.id.et_mot_de_passe,
                "Saisissez votre mot de passe");
        if (!emailOk || !motDePasseOk) {
            return;
        }
        // TODO (Membre 1) : vérifier l'e-mail et le mot de passe dans la base,
        // puis passer le vrai rôle de l'utilisateur. Sans rôle, CarActivity applique son MODE_TEST.
        ouvrirVoitures(null);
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
