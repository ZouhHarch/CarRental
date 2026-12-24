package com.example.carrental.view;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.carrental.R;
import com.example.carrental.model.Reservation;
import com.example.carrental.util.DateHelper;

import java.util.Locale;

public class ReservationAdapter extends ListAdapter<Reservation, ReservationAdapter.VH> {

    private final boolean afficherClient;   // true côté agent
    private final OnItemClickListener<Reservation> listener;

    public ReservationAdapter(boolean afficherClient, OnItemClickListener<Reservation> listener) {
        super(DIFF);
        this.afficherClient = afficherClient;
        this.listener = listener;
    }

    private static final DiffUtil.ItemCallback<Reservation> DIFF = new DiffUtil.ItemCallback<Reservation>() {
        @Override public boolean areItemsTheSame(@NonNull Reservation a, @NonNull Reservation b) {
            return a.getId() == b.getId();
        }
        @Override public boolean areContentsTheSame(@NonNull Reservation a, @NonNull Reservation b) {
            return a.getStatut() == b.getStatut() && a.getPrixTotal() == b.getPrixTotal()
                    && a.getDateDebut().equals(b.getDateDebut()) && a.getDateFin().equals(b.getDateFin());
        }
    };

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reservation, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Reservation r = getItem(position);
        h.tvVoiture.setText(r.getLibelleVoiture());
        h.tvClient.setVisibility(afficherClient ? View.VISIBLE : View.GONE);
        h.tvClient.setText("Client : " + r.getNomClient());
        h.tvDates.setText("Du " + DateHelper.formater(r.getDateDebut()) + " au " + DateHelper.formater(r.getDateFin()));
        h.tvPrix.setText(String.format(Locale.FRANCE, "Prix indicatif : %.2f DH", r.getPrixTotal()));
        h.tvStatut.setText(r.getStatut().name().replace('_', ' '));
        h.tvStatut.setTextColor(couleur(r));
        h.itemView.setOnClickListener(x -> listener.onItemClick(r));
    }

    private int couleur(Reservation r) {
        switch (r.getStatut()) {
            case EN_ATTENTE: return Color.parseColor("#F9A825");
            case CONFIRMEE:  return Color.parseColor("#2E7D32");
            case EN_COURS:   return Color.parseColor("#1565C0");
            case TERMINEE:   return Color.parseColor("#616161");
            default:         return Color.parseColor("#C62828");
        }
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvVoiture, tvClient, tvDates, tvPrix, tvStatut;
        VH(View v) {
            super(v);
            tvVoiture = v.findViewById(R.id.tvVoiture);
            tvClient = v.findViewById(R.id.tvClient);
            tvDates = v.findViewById(R.id.tvDates);
            tvPrix = v.findViewById(R.id.tvPrix);
            tvStatut = v.findViewById(R.id.tvStatut);
        }
    }
}

