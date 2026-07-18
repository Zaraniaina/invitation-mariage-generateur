package com.zid.service;

import com.zid.entity.Mariage;
import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion du mariage.
 */
public interface MariageService {

    /**
     * Récupère le mariage actif (le premier/unique).
     * 
     * @return Optional du mariage actif
     */
    Optional<Mariage> getMariageActif();

    /**
     * Récupère tous les mariages.
     * 
     * @return liste de tous les mariages
     */
    List<Mariage> getAllMariages();

    /**
     * Récupère un mariage par son ID.
     * 
     * @param id l'identifiant du mariage
     * @return Optional du mariage
     */
    Optional<Mariage> getMariageById(Long id);

    /**
     * Crée ou met à jour un mariage.
     * 
     * @param mariage le mariage à sauvegarder
     * @return le mariage sauvegardé
     */
    Mariage saveMariage(Mariage mariage);

    /**
     * Supprime un mariage par son ID.
     * 
     * @param id l'identifiant du mariage à supprimer
     */
    void deleteMariage(Long id);

    /**
     * Vérifie si un mariage existe déjà.
     * 
     * @return true si au moins un mariage existe
     */
    boolean existsMariage();
}