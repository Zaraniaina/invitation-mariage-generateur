package com.zid.repository;

import com.zid.entity.Invite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour l'entité Invité.
 * Fournit les opérations CRUD, recherche par nom et tri par table.
 */
@Repository
public interface InviteRepository extends JpaRepository<Invite, Long> {

    /**
     * Récupère tous les invités triés par numéro de table.
     * 
     * @return liste des invités ordonnés par table
     */
    List<Invite> findAllByOrderByNumeroTableAsc();

    /**
     * Recherche des invités par nom (insensible à la casse, recherche partielle).
     * 
     * @param nom fragment du nom à rechercher
     * @return liste des invités correspondants
     */
    List<Invite> findByNomInviteContainingIgnoreCase(String nom);

    /**
     * Recherche des invités par nom triés par numéro de table.
     * 
     * @param nom fragment du nom à rechercher
     * @return liste des invités correspondants triés par table
     */
    List<Invite> findByNomInviteContainingIgnoreCaseOrderByNumeroTableAsc(String nom);

    /**
     * Trouve le numéro de table maximum utilisé.
     * 
     * @return Optional du numéro de table max
     */
    @Query("SELECT MAX(i.numeroTable) FROM Invite i")
    Optional<Integer> findMaxNumeroTable();

    /**
     * Compte le nombre de tables distinctes utilisées.
     * 
     * @return nombre de tables distinctes
     */
    @Query("SELECT COUNT(DISTINCT i.numeroTable) FROM Invite i")
    long countDistinctNumeroTable();

    /**
     * Calcule la somme du nombre de personnes de tous les invités.
     * 
     * @return total des personnes invitées
     */
    @Query("SELECT COALESCE(SUM(i.nombrePersonnes), 0) FROM Invite i")
    int sumNombrePersonnes();
}