package com.example.carrental.view.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.carrental.R;
import com.example.carrental.data.Resource;
import com.example.carrental.data.Status;
import com.example.carrental.model.Client;
import com.example.carrental.viewmodel.AuthViewModel;
import java.text.*;
import java.util.Locale;

public class RegisterFragment extends Fragment {
    public RegisterFragment() { super(R.layout.fragment_register); }

    @Override public void onViewCreated(@NonNull View v, Bundle b) {
        AuthViewModel vm = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        Button bouton = v.findViewById(R.id.btnInscription);
        v.findViewById(R.id.btnRetour).setOnClickListener(x ->
                requireActivity().finish());

        bouton.setOnClickListener(x -> {
            Client c = new Client();
            c.setNom(lire(v, R.id.etNom));
            c.setPrenom(lire(v, R.id.etPrenom));
            c.setEmail(lire(v, R.id.etEmail).toLowerCase());
            c.setTelephone(lire(v, R.id.etTelephone));
            c.setNumeroPermis(lire(v, R.id.etPermis));
            c.setMotDePasse(((EditText) v.findViewById(R.id.etMdp)).getText().toString());

            if (c.getNom().isEmpty() || c.getPrenom().isEmpty() || c.getNumeroPermis().isEmpty()
                    || !Patterns.EMAIL_ADDRESS.matcher(c.getEmail()).matches()
                    || c.getMotDePasse().length() < 6) {
                message("Vérifiez les champs saisis");
                return;
            }
            try {
                SimpleDateFormat f = new SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE);
                f.setLenient(false);
                c.setDateNaissance(f.parse(lire(v, R.id.etNaissance)));
            } catch (ParseException e) {
                message("Date invalide");
                return;
            }
            vm.sInscrire(c);
        });

        vm.getUtilisateur().observe(getViewLifecycleOwner(), r -> {
            bouton.setEnabled(r.getStatus() != Status.LOADING);
            if (r.getStatus() == Status.ERROR) message(r.getMessage());
        });
    }

    private String lire(View v, int id) {
        return ((EditText) v.findViewById(id)).getText().toString().trim();
    }
    private void message(String m) {
        Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show();
    }
}