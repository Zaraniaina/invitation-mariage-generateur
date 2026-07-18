package com.zid.repository;

import com.zid.entity.Programme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Programme.
 * Fournit les opérations CRUD et la gestion de l'ordre des activités.
 */
@Repository
public interface ProgrammeRepository extends JpaRepository<Programme, Long> {

    /**
     * Récupère tous les programmes triés par ordre.
     * 
     * @return liste des programmes ordonnés
     */
    List<Programme> findAllByOrderByOrdreAsc();

    /**
     * Trouve le programme avec l'ordre maximum.
     * 
     * @return Optional du programme avec l'ordre le plus élevé
     */
    Optional<Programme> findFirstByOrderByOrdreDesc();

    /**
     * Trouve le programme avec l'ordre minimum.
     * 
     * @return Optional du programme avec l'ordre le plus bas
     */
    Optional<Programme> findFirstByOrderByOrdreAsc();

    /**
     * Trouve un programme par son ordre exact.
     * 
     * @param ordre l'ordre à rechercher
     * @return Optional du programme
     */
    Optional<Programme> findByOrdre(Integer ordre);

    /**
     * Vérifie si un ordre existe déjà.
     * 
     * @param ordre l'ordre à vérifier
     * @return true si l'ordre existe
     */
    boolean existsByOrdre(Integer ordre);

    /**
     * Décale les ordres supérieurs ou égaux à une valeur donnée (pour insertion).
     * 
     * @param ordre l'ordre à partir duquel décaler
     * @return nombre de lignes modifiées
     */
    @Modifying
    @Transactional
    @Query("UPDATE Programme p SET p.ordre = p.ordre + 1 WHERE p.ordre >= :ordre")
    int shiftOrdresFrom(@Param("ordre") Integer ordre);

    /**
     * Décale les ordres dans un intervalle (pour monter/descendre).
     * 
     * @param ordreMin ordre minimum de l'intervalle
     * @param ordreMax ordre maximum de l'intervalle
     * @param delta    décalage (+1 ou -1)
     * @return nombre de lignes modifiées
     */
    @Modifying
    @Transactional
    @Query("UPDATE Programme p SET p.ordre = p.ordre + :delta WHERE p.ordre BETWEEN :ordreMin AND :ordreMax")
    int shiftOrdresBetween(@Param("ordreMin") Integer ordreMin, @Param("ordreMax") Integer ordreMax,
            @Param("delta") Integer delta);
}