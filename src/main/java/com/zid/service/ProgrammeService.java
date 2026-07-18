package com.zid.service;

import com.zid.entity.Programme;
import java.util.List;
import java.util.Optional;

/**
 * Interface de service pour la gestion du programme du mariage.
 */
public interface ProgrammeService {

    /**
     * Récupère tous les éléments du programme triés par ordre.
     * 
     * @return liste des activités du programme ordonnées
     */
    List<Programme> getAllProgramme();

    /**
     * Récupère un élément du programme par son ID.
     * 
     * @param id l'identifiant de l'activité
     * @return Optional de l'activité
     */
    Optional<Programme> getProgrammeById(Long id);

    /**
     * Crée un nouvel élément de programme.
     * 
     * @param programme l'activité à créer
     * @return l'activité créée avec son ID
     */
    Programme createProgramme(Programme programme);

    /**
     * Met à jour un élément de programme existant.
     * 
     * @param id        l'identifiant de l'activité à mettre à jour
     * @param programme les nouvelles données
     * @return l'activité mise à jour
     */
    Programme updateProgramme(Long id, Programme programme);

    /**
     * Supprime un élément de programme.
     * 
     * @param id l'identifiant de l'activité à supprimer
     */
    void deleteProgramme(Long id);

    /**
     * Monte un élément dans l'ordre (diminue son ordre).
     * 
     * @param id l'identifiant de l'activité à monter
     * @return l'activité déplacée
     */
    Programme monterOrdre(Long id);

    /**
     * Descend un élément dans l'ordre (augmente son ordre).
     * 
     * @param id l'identifiant de l'activité à descendre
     * @return l'activité déplacée
     */
    Programme descendreOrdre(Long id);

    /**
     * Réordonne automatiquement les ordres pour qu'ils soient séquentiels (1, 2,
     * 3...).
     */
    void reordonnerSequentiel();

    /**
     * Vérifie si un ordre est déjà utilisé.
     * 
     * @param ordre l'ordre à vérifier
     * @return true si l'ordre existe
     */
    boolean existsByOrdre(Integer ordre);

    /**
     * Trouve le prochain ordre disponible.
     * 
     * @return le prochain ordre (max + 1)
     */
    int getNextOrdre();
}