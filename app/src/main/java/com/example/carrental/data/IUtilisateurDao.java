package com.example.carrental.data;

import com.example.carrental.model.*;
import java.util.List;

public interface IUtilisateurDao {
    long inserer(Utilisateur u);
    int modifier(Utilisateur u);
    int supprimer(int id);
    Utilisateur trouverParEmail(String email);
    List<Client> getClients();
    List<Agent> getAgents();
}