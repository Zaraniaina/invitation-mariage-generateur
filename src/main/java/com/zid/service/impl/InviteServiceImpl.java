package com.zid.service.impl;

import com.zid.entity.Invite;
import com.zid.repository.InviteRepository;
import com.zid.service.InviteService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service de gestion des invités.
 */
@Service
@Transactional
public class InviteServiceImpl implements InviteService {

    private final InviteRepository inviteRepository;

    public InviteServiceImpl(InviteRepository inviteRepository) {
        this.inviteRepository = inviteRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invite> getAllInvites() {
        return inviteRepository.findAllByOrderByNumeroTableAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Invite> getInviteById(Long id) {
        return inviteRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Invite> searchByNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            return getAllInvites();
        }
        return inviteRepository.findByNomInviteContainingIgnoreCaseOrderByNumeroTableAsc(nom.trim());
    }

    @Override
    public Invite createInvite(Invite invite) {
        return inviteRepository.save(invite);
    }

    @Override
    public Invite updateInvite(Long id, Invite invite) {
        Invite existing = inviteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invité non trouvé avec l'ID: " + id));

        existing.setNomInvite(invite.getNomInvite());
        existing.setNombrePersonnes(invite.getNombrePersonnes());
        existing.setNumeroTable(invite.getNumeroTable());

        return inviteRepository.save(existing);
    }

    @Override
    public void deleteInvite(Long id) {
        if (!inviteRepository.existsById(id)) {
            throw new IllegalArgumentException("Invité non trouvé avec l'ID: " + id);
        }
        inviteRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public long countInvites() {
        return inviteRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public int sumNombrePersonnes() {
        return inviteRepository.sumNombrePersonnes();
    }

    @Override
    @Transactional(readOnly = true)
    public long countTablesUtilisees() {
        return inviteRepository.countDistinctNumeroTable();
    }

    @Override
    @Transactional(readOnly = true)
    public int getNextNumeroTable() {
        return inviteRepository.findMaxNumeroTable()
                .map(max -> max + 1)
                .orElse(1);
    }
}