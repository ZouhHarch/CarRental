package com.example.carrental.view;



/** INTERFACE PARTAGÉE (utilisée aussi par UtilisateurAdapter et ReservationAdapter). */
public interface OnItemClickListener<T> {
    void onItemClick(T item);
}
