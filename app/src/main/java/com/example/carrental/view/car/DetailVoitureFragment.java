package com.example.carrental.view.car;



import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.PagerSnapHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carrental.R;
import com.example.carrental.data.Status;
import com.example.carrental.model.StatutVoiture;
import com.example.carrental.model.Voiture;
import com.example.carrental.viewmodel.VoitureViewModel;

import java.util.Collections;
import java.util.List;

/** Détail d'une voiture : photos (défilement horizontal), caractéristiques, bouton Réserver. */
public class DetailVoitureFragment extends Fragment {

    private static final String ARG_ID = "id_voiture";

    public static DetailVoitureFragment newInstance(int idVoiture) {
        DetailVoitureFragment fragment = new DetailVoitureFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_ID, idVoiture);
        fragment.setArguments(args);
        return fragment;
    }

    private VoitureViewModel viewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_detail_voiture, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View vue, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(vue, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(VoitureViewModel.class);

        RecyclerView rvPhotos = vue.findViewById(R.id.rv_photos);
        TextView tvPhotosHint = vue.findViewById(R.id.tv_photos_hint);
        TextView tvTitre = vue.findViewById(R.id.tv_titre);
        TextView tvPrix = vue.findViewById(R.id.tv_prix);
        TextView tvStatut = vue.findViewById(R.id.tv_statut);
        TextView tvAnnee = vue.findViewById(R.id.tv_annee);
        TextView tvImmat = vue.findViewById(R.id.tv_immatriculation);
        TextView tvPlaces = vue.findViewById(R.id.tv_places);
        TextView tvCarburant = vue.findViewById(R.id.tv_carburant);
        TextView tvBoite = vue.findViewById(R.id.tv_boite);
        TextView tvCategorie = vue.findViewById(R.id.tv_categorie);
        Button btnReserver = vue.findViewById(R.id.btn_reserver);
        ProgressBar progress = vue.findViewById(R.id.progress);

        rvPhotos.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        new PagerSnapHelper().attachToRecyclerView(rvPhotos);

        viewModel.getVoitureSelectionnee().observe(getViewLifecycleOwner(), resultat -> {
            if (resultat == null) return;
            progress.setVisibility(resultat.getStatus() == Status.LOADING ? View.VISIBLE : View.GONE);

            if (resultat.getStatus() == Status.ERROR) {
                Toast.makeText(requireContext(), resultat.getMessage(), Toast.LENGTH_LONG).show();
                return;
            }
            if (resultat.getStatus() != Status.SUCCESS || resultat.getData() == null) return;

            Voiture v = resultat.getData();
            rvPhotos.setAdapter(new PhotosAdapter(v.getPhotos()));
            tvPhotosHint.setVisibility(v.getPhotos().size() > 1 ? View.VISIBLE : View.GONE);

            tvTitre.setText(v.getTitre());
            tvPrix.setText(UiUtils.formaterPrix(v.getPrixParJour()));
            UiUtils.afficherStatut(tvStatut, v.getStatut());
            tvAnnee.setText("Année : " + v.getAnnee());
            tvImmat.setText("Immatriculation : " + v.getImmatriculation());
            tvPlaces.setText("Places : " + v.getNbPlaces());
            tvCarburant.setText("Carburant : " + v.getCarburant());
            tvBoite.setText("Boîte : " + v.getBoite());
            tvCategorie.setText("Catégorie : " + (v.getCategorie() != null ? v.getCategorie().getLibelle() : "Non classée"));

            // Le bouton Réserver n'est proposé qu'aux non-agents et si la voiture est disponible
            boolean peutReserver = !((CarActivity) requireActivity()).estAgent()
                    && v.getStatut() == StatutVoiture.DISPONIBLE;
            btnReserver.setVisibility(peutReserver ? View.VISIBLE : View.GONE);
            btnReserver.setOnClickListener(x -> ((CarActivity) requireActivity()).ouvrirReservation(v));
        });

        viewModel.chargerDetail(requireArguments().getInt(ARG_ID));
    }

    // ---------------------------------------------------------------------
    // Adapter interne des photos
    // ---------------------------------------------------------------------

    private static class PhotosAdapter extends RecyclerView.Adapter<PhotosAdapter.PhotoViewHolder> {
        private final List<String> photos;

        PhotosAdapter(List<String> photos) {
            // Sans photo : un seul élément null => l'icône de voiture est affichée
            this.photos = photos.isEmpty() ? Collections.singletonList((String) null) : photos;
        }

        @NonNull
        @Override
        public PhotoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View vue = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_photo, parent, false);
            return new PhotoViewHolder(vue);
        }

        @Override
        public void onBindViewHolder(@NonNull PhotoViewHolder holder, int position) {
            UiUtils.chargerImage(holder.imgPhoto, photos.get(position));
        }

        @Override
        public int getItemCount() {
            return photos.size();
        }

        static class PhotoViewHolder extends RecyclerView.ViewHolder {
            final ImageView imgPhoto;

            PhotoViewHolder(@NonNull View itemView) {
                super(itemView);
                imgPhoto = itemView.findViewById(R.id.img_photo);
            }
        }
    }
}