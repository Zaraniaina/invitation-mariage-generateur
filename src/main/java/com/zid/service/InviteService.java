package com.zid.service;

import com.zid.entity.Invite;
import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion des invités.
 */
public interface InviteService {

    /**
     * Récupère tous les invités triés par numéro de table.
     * 
     * @return liste des invités ordonnés par table
     */
    List<Invite> getAllInvites();

    /**
     * Récupère un invité par son ID.
     * 
     * @param id l'identifiant de l'invité
     * @return Optional de l'invité
     */
    Optional<Invite> getInviteById(Long id);

    /**
     * Recherche des invités par nom (recherche partielle, insensible à la casse).
     * 
     * @param nom fragment du nom à rechercher
     * @return liste des invités correspondants triés par table
     */
    List<Invite> searchByNom(String nom);

    /**
     * Crée un nouvel invité.
     * 
     * @param invite l'invité à créer
     * @return l'invité créé avec son ID
     */
    Invite createInvite(Invite invite);

    /**
     * Met à jour un invité existant.
     * 
     * @param id     l'identifiant de l'invité à mettre à jour
     * @param invite les nouvelles données
     * @return l'invité mis à jour
     */
    Invite updateInvite(Long id, Invite invite);

    /**
     * Supprime un invité.
     * 
     * @param id l'identifiant de l'invité à supprimer
     */
    void deleteInvite(Long id);

    /**
     * Compte le nombre total d'invités.
     * 
     * @return nombre d'invités
     */
    long countInvites();

    /**
     * Calcule le nombre total de personnes invitées (somme de nombrePersonnes).
     * 
     * @return total des personnes
     */
    int sumNombrePersonnes();

    /**
     * Compte le nombre de tables distinctes utilisées.
     * 
     * @return nombre de tables
     */
    long countTablesUtilisees();

    /**
     * Trouve le prochain numéro de table disponible.
     * 
     * @return prochain numéro de table (max + 1)
     */
    int getNextNumeroTable();
}