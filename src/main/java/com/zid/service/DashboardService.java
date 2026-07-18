package com.zid.service;

import com.zid.entity.Mariage;
import java.util.Optional;

/**
 * Interface de service pour le tableau de bord.
 * Fournit les statistiques agrégées.
 */
public interface DashboardService {

    /**
     * Récupère le nombre total d'invités.
     * 
     * @return nombre d'invités
     */
    long getTotalInvites();

    /**
     * Récupère le nombre total de personnes invitées.
     * 
     * @return somme des nombrePersonnes
     */
    int getTotalPersonnes();

    /**
     * Récupère le nombre de tables utilisées.
     * 
     * @return nombre de tables distinctes
     */
    long getTablesUtilisees();

    /**
     * Récupère le nombre d'activités du programme.
     * 
     * @return nombre d'activités
     */
    long getActivitesCount();

    /**
     * Récupère la date du mariage.
     * 
     * @return Optional de la date du mariage
     */
    Optional<java.time.LocalDate> getDateMariage();

    /**
     * Récupère le mariage complet pour affichage.
     * 
     * @return Optional du mariage
     */
    Optional<Mariage> getMariage();
}