package com.example.carrental.view.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.carrental.R;
import com.example.carrental.data.Status;
import com.example.carrental.view.car.CarActivity;
import com.example.carrental.viewmodel.AuthViewModel;

/** Écran d'inscription. */
public class AuthActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.conteneur, new RegisterFragment())
                    .commit();
        }

        AuthViewModel vm = new ViewModelProvider(this).get(AuthViewModel.class);
        vm.getUtilisateur().observe(this, r -> {
            if (r.getStatus() == Status.SUCCESS) {
                Intent intent = new Intent(this, CarActivity.class);
                intent.putExtra(CarActivity.EXTRA_ROLE, r.getData().getRole());
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }
}