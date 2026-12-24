package com.example.carrental.view.client;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.carrental.MainActivity;
import com.example.carrental.R;
import com.example.carrental.data.Status;
import com.example.carrental.model.Utilisateur;
import com.example.carrental.viewmodel.UtilisateurViewModel;

public class ProfilFragment extends Fragment {
    private Utilisateur utilisateur;

    public ProfilFragment() { super(R.layout.fragment_profil); }

    @Override
    public void onViewCreated(@NonNull View v, Bundle b) {
        UtilisateurViewModel vm = new ViewModelProvider(this).get(UtilisateurViewModel.class);
        EditText nom = v.findViewById(R.id.etProfilNom);
        EditText prenom = v.findViewById(R.id.etProfilPrenom);
        EditText telephone = v.findViewById(R.id.etProfilTelephone);
        TextView infos = v.findViewById(R.id.tvProfilInfos);
        View enregistrer = v.findViewById(R.id.btnEnregistrer);
        enregistrer.setEnabled(false);

        vm.getProfil().observe(getViewLifecycleOwner(), r -> {
            if (r.getStatus() == Status.SUCCESS) {
                utilisateur = r.getData();
                infos.setText(utilisateur.getEmail() + "\nRôle : " + utilisateur.getRole());
                nom.setText(utilisateur.getNom());
                prenom.setText(utilisateur.getPrenom());
                telephone.setText(utilisateur.getTelephone());
                enregistrer.setEnabled(true);
            } else if (r.getStatus() == Status.ERROR) {
                message(r.getMessage());
            }
        });

        enregistrer.setOnClickListener(x -> {
            String n = nom.getText().toString().trim();
            String p = prenom.getText().toString().trim();
            if (n.isEmpty() || p.isEmpty()) {
                message("Le nom et le prénom sont obligatoires");
                return;
            }
            utilisateur.setNom(n);
            utilisateur.setPrenom(p);
            utilisateur.setTelephone(telephone.getText().toString().trim());
            vm.modifierProfil(utilisateur).observe(getViewLifecycleOwner(), r -> {
                if (r.getStatus() == Status.SUCCESS) message("Profil mis à jour");
                else if (r.getStatus() == Status.ERROR) message(r.getMessage());
            });
        });

        v.findViewById(R.id.btnDeconnexion).setOnClickListener(x -> {
            vm.seDeconnecter();
            Intent intent = new Intent(requireContext(), MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void message(String m) {
        Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show();
    }
}