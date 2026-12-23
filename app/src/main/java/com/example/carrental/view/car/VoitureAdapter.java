package com.example.carrental.view.car;



import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carrental.R;
import com.example.carrental.model.Voiture;
import com.example.carrental.view.OnItemClickListener;

/**
 * Adapter des voitures.
 * modeGestion = false : catalogue (client / visiteur)
 * modeGestion = true  : gestion (agent) => boutons Modifier / Statut / Supprimer
 */
public class VoitureAdapter extends ListAdapter<Voiture, VoitureAdapter.VoitureViewHolder> {

    public interface ActionListener {
        void onModifier(Voiture voiture);

        void onChangerStatut(Voiture voiture);

        void onSupprimer(Voiture voiture);
    }

    private final boolean modeGestion;
    private final OnItemClickListener<Voiture> clickListener;
    @Nullable
    private final ActionListener actionListener;

    public VoitureAdapter(boolean modeGestion,
                          OnItemClickListener<Voiture> clickListener,
                          @Nullable ActionListener actionListener) {
        super(DIFF);
        this.modeGestion = modeGestion;
        this.clickListener = clickListener;
        this.actionListener = actionListener;
    }

    private static final DiffUtil.ItemCallback<Voiture> DIFF = new DiffUtil.ItemCallback<Voiture>() {
        @Override
        public boolean areItemsTheSame(@NonNull Voiture ancien, @NonNull Voiture nouveau) {
            return ancien.getId() == nouveau.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Voiture ancien, @NonNull Voiture nouveau) {
            return ancien.equals(nouveau);
        }
    };

    @NonNull
    @Override
    public VoitureViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_voiture, parent, false);
        return new VoitureViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull VoitureViewHolder holder, int position) {
        Voiture v = getItem(position);

        UiUtils.chargerImage(holder.imgVoiture, v.getPremierePhoto());
        holder.tvTitre.setText(v.getTitre());
        holder.tvDetails.setText(v.getAnnee() + " • " + v.getCarburant() + " • " + v.getBoite());

        String places = v.getNbPlaces() + " places";
        if (v.getCategorie() != null) {
            places += " • " + v.getCategorie().getLibelle();
        }
        holder.tvPlaces.setText(places);
        holder.tvPrix.setText(UiUtils.formaterPrix(v.getPrixParJour()));
        UiUtils.afficherStatut(holder.tvStatut, v.getStatut());

        holder.itemView.setOnClickListener(x -> clickListener.onItemClick(v));

        if (modeGestion && actionListener != null) {
            holder.layoutActions.setVisibility(View.VISIBLE);
            holder.btnModifier.setOnClickListener(x -> actionListener.onModifier(v));
            holder.btnStatut.setOnClickListener(x -> actionListener.onChangerStatut(v));
            holder.btnSupprimer.setOnClickListener(x -> actionListener.onSupprimer(v));
        } else {
            holder.layoutActions.setVisibility(View.GONE);
        }
    }

    static class VoitureViewHolder extends RecyclerView.ViewHolder {
        final ImageView imgVoiture;
        final TextView tvTitre, tvDetails, tvPlaces, tvPrix, tvStatut;
        final LinearLayout layoutActions;
        final TextView btnModifier, btnStatut, btnSupprimer;

        VoitureViewHolder(@NonNull View itemView) {
            super(itemView);
            imgVoiture = itemView.findViewById(R.id.img_voiture);
            tvTitre = itemView.findViewById(R.id.tv_titre);
            tvDetails = itemView.findViewById(R.id.tv_details);
            tvPlaces = itemView.findViewById(R.id.tv_places);
            tvPrix = itemView.findViewById(R.id.tv_prix);
            tvStatut = itemView.findViewById(R.id.tv_statut);
            layoutActions = itemView.findViewById(R.id.layout_actions);
            btnModifier = itemView.findViewById(R.id.btn_modifier);
            btnStatut = itemView.findViewById(R.id.btn_statut);
            btnSupprimer = itemView.findViewById(R.id.btn_supprimer);
        }
    }
}