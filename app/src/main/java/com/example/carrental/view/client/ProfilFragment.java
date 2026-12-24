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
import com.example.carrental.model.Client;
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
        EditText permis = v.findViewById(R.id.etProfilPermis);
        EditText ancienMdp = v.findViewById(R.id.etAncienMdp);
        EditText nouveauMdp = v.findViewById(R.id.etNouveauMdp);
        TextView infos = v.findViewById(R.id.tvProfilInfos);
        View enregistrer = v.findViewById(R.id.btnEnregistrer);
        enregistrer.setEnabled(false);

        v.findViewById(R.id.btnRetour).setOnClickListener(x ->
                getParentFragmentManager().popBackStack());

        vm.getProfil().observe(getViewLifecycleOwner(), r -> {
            if (r.getStatus() == Status.SUCCESS) {
                utilisateur = r.getData();
                infos.setText(utilisateur.getEmail() + "\nRôle : " + utilisateur.getRole());
                nom.setText(utilisateur.getNom());
                prenom.setText(utilisateur.getPrenom());
                telephone.setText(utilisateur.getTelephone());
                if (utilisateur instanceof Client) {
                    permis.setText(((Client) utilisateur).getNumeroPermis());
                    permis.setVisibility(View.VISIBLE);
                    v.findViewById(R.id.tvPermis).setVisibility(View.VISIBLE);
                }
                enregistrer.setEnabled(true);
            } else if (r.getStatus() == Status.ERROR) {
                message(r.getMessage());
            }
        });

        enregistrer.setOnClickListener(x -> {
            String n = nom.getText().toString().trim();
            String p = prenom.getText().toString().trim();
            String numero = permis.getText().toString().trim();
            String ancien = ancienMdp.getText().toString();
            String nouveau = nouveauMdp.getText().toString();

            if (n.isEmpty() || p.isEmpty()
                    || (utilisateur instanceof Client && numero.isEmpty())) {
                message("Remplissez le nom, le prénom et le permis");
                return;
            }
            if (!nouveau.isEmpty() && nouveau.length() < 6) {
                message("Nouveau mot de passe : 6 caractères minimum");
                return;
            }

            utilisateur.setNom(n);
            utilisateur.setPrenom(p);
            utilisateur.setTelephone(telephone.getText().toString().trim());
            if (utilisateur instanceof Client) {
                ((Client) utilisateur).setNumeroPermis(numero);
            }

            (nouveau.isEmpty()
                    ? vm.modifierProfil(utilisateur)
                    : vm.changerMotDePasse(utilisateur, ancien, nouveau))
                    .observe(getViewLifecycleOwner(), r -> {
                        if (r.getStatus() == Status.SUCCESS) {
                            ancienMdp.setText("");
                            nouveauMdp.setText("");
                            message("Profil mis à jour");
                        } else if (r.getStatus() == Status.ERROR) {
                            message(r.getMessage());
                        }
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