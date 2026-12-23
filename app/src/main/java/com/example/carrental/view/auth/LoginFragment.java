package com.example.carrental.view.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.carrental.R;
import com.example.carrental.data.Resource;
import com.example.carrental.data.Status;
import com.example.carrental.viewmodel.AuthViewModel;

public class LoginFragment extends Fragment {
    public LoginFragment() { super(R.layout.fragment_login); }

    @Override public void onViewCreated(@NonNull View v, Bundle b) {
        AuthViewModel vm = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        EditText email = v.findViewById(R.id.etEmail), mdp = v.findViewById(R.id.etMdp);
        Button connexion = v.findViewById(R.id.btnConnexion);

        connexion.setOnClickListener(x -> {
            String e = email.getText().toString().trim().toLowerCase();
            String m = mdp.getText().toString();
            if (e.isEmpty() || m.isEmpty()) {
                Toast.makeText(getContext(), "Remplissez tous les champs", Toast.LENGTH_SHORT).show();
            } else vm.seConnecter(e, m);
        });
        v.findViewById(R.id.btnVersInscription).setOnClickListener(x ->
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.conteneur, new RegisterFragment())
                        .addToBackStack(null).commit());

        vm.getUtilisateur().observe(getViewLifecycleOwner(), r -> {
            connexion.setEnabled(r.getStatus() != Status.LOADING);
            if (r.getStatus() == Status.ERROR)
                Toast.makeText(getContext(), r.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}