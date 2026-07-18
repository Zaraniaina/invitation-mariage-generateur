package com.zid.repository;

import com.zid.entity.Mariage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Mariage.
 * Fournit les opérations CRUD de base et des méthodes de recherche
 * personnalisées.
 */
@Repository
public interface MariageRepository extends JpaRepository<Mariage, Long> {

    /**
     * Récupère le premier (et unique) mariage enregistré.
     * 
     * @return Optional contenant le mariage s'il existe
     */
    Optional<Mariage> findFirstByOrderByIdAsc();

    /**
     * Vérifie s'il existe déjà un mariage en base.
     * 
     * @return true si au moins un mariage existe
     */
    boolean existsByIdIsNotNull();

    /**
     * Récupère tous les mariages (pour l'admin CRUD).
     * 
     * @return liste de tous les mariages
     */
    List<Mariage> findAllByOrderByIdAsc();
}