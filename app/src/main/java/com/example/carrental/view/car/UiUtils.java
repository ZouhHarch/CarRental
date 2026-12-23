package com.example.carrental.view.car;


import android.content.Context;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.example.carrental.R;
import com.example.carrental.model.StatutVoiture;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Petites fonctions d'affichage partagées par les écrans du module Voitures. */
public final class UiUtils {

    private UiUtils() {
    }

    /** Adapter de Spinner. Si premierElement n'est pas null, il est ajouté en tête (ex : "Tous"). */
    public static ArrayAdapter<Object> adapter(Context context, List<?> valeurs, String premierElement) {
        List<Object> liste = new ArrayList<>();
        if (premierElement != null) liste.add(premierElement);
        liste.addAll(valeurs);
        ArrayAdapter<Object> adapter = new ArrayAdapter<>(context, android.R.layout.simple_spinner_item, liste);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adapter;
    }

    public static String formaterPrix(double prix) {
        if (prix == Math.floor(prix)) {
            return String.format(Locale.FRANCE, "%.0f DH / jour", prix);
        }
        return String.format(Locale.FRANCE, "%.2f DH / jour", prix);
    }

    public static int couleurStatut(Context context, StatutVoiture statut) {
        int res;
        switch (statut) {
            case LOUE:
                res = R.color.statut_loue;
                break;
            case EN_MAINTENANCE:
                res = R.color.statut_maintenance;
                break;
            default:
                res = R.color.statut_disponible;
        }
        return ContextCompat.getColor(context, res);
    }

    /** Affiche le statut dans un TextView ayant le fond @drawable/bg_badge. */
    public static void afficherStatut(TextView badge, StatutVoiture statut) {
        badge.setText(statut.getLibelle());
        Drawable fond = badge.getBackground();
        if (fond != null) {
            fond.mutate().setTint(couleurStatut(badge.getContext(), statut));
        }
    }

    /** Charge une image (URI de la galerie ou URL). Affiche une icône de voiture si absente. */
    public static void chargerImage(ImageView imageView, String source) {
        if (source == null || source.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_car_placeholder);
            return;
        }
        Glide.with(imageView)
                .load(Uri.parse(source))
                .placeholder(R.drawable.ic_car_placeholder)
                .error(R.drawable.ic_car_placeholder)
                .centerCrop()
                .into(imageView);
    }

    public static double lireDouble(String texte) {
        try {
            return Double.parseDouble(texte.trim().replace(',', '.'));
        } catch (Exception e) {
            return 0;
        }
    }

    public static int lireEntier(String texte) {
        try {
            return Integer.parseInt(texte.trim());
        } catch (Exception e) {
            return 0;
        }
    }
}
