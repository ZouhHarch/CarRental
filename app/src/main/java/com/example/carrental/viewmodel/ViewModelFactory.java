package com.example.carrental.viewmodel;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.carrental.data.DatabaseHelper;
import com.example.carrental.data.ReservationDao;
import com.example.carrental.data.StatistiqueDao;
import com.example.carrental.repository.ReservationRepository;
import com.example.carrental.repository.StatistiqueRepository;

/**
 * CLASSE PARTAGÉE entre les 3 membres.
 * Chaque membre ajoute SON bloc "if" pour ses ViewModels.
 *
 * Utilisation dans un Fragment :
 *   new ViewModelProvider(requireActivity(), new ViewModelFactory(requireContext()))
 *           .get(ReservationViewModel.class);
 */
public class ViewModelFactory implements ViewModelProvider.Factory {

    private final Context context;

    public ViewModelFactory(Context context) {
        // On garde le contexte de l'application pour éviter les fuites mémoire
        this.context = context.getApplicationContext();
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        DatabaseHelper db = DatabaseHelper.getInstance(context);

        // ===== Membre 3 : réservations et statistiques =====
        if (modelClass.isAssignableFrom(ReservationViewModel.class)) {
            return (T) new ReservationViewModel(new ReservationRepository(new ReservationDao(db)));
        }
        if (modelClass.isAssignableFrom(StatistiqueViewModel.class)) {
            return (T) new StatistiqueViewModel(new StatistiqueRepository(new StatistiqueDao(db)));
        }

        // ===== Membre 2 : voitures (à décommenter et adapter au constructeur réel) =====
        // if (modelClass.isAssignableFrom(VoitureViewModel.class)) {
        //     return (T) new VoitureViewModel(new VoitureRepository(new VoitureDao(db)));
        // }

        // ===== Membre 1 : comptes et utilisateurs (à décommenter et adapter) =====
        // if (modelClass.isAssignableFrom(AuthViewModel.class)) {
        //     return (T) new AuthViewModel(new AuthRepository(new UtilisateurDao(db), new SessionManager(context)));
        // }
        // if (modelClass.isAssignableFrom(UtilisateurViewModel.class)) {
        //     return (T) new UtilisateurViewModel(new UtilisateurRepository(new UtilisateurDao(db)));
        // }

        throw new IllegalArgumentException("ViewModel inconnu : " + modelClass.getName());
    }
}
