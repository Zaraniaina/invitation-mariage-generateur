package com.zid.service.impl;

import com.zid.entity.Mariage;
import com.zid.repository.InviteRepository;
import com.zid.repository.MariageRepository;
import com.zid.repository.ProgrammeRepository;
import com.zid.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * Implémentation du service pour le tableau de bord.
 * Fournit les statistiques agrégées.
 */
@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final MariageRepository mariageRepository;
    private final InviteRepository inviteRepository;
    private final ProgrammeRepository programmeRepository;

    public DashboardServiceImpl(MariageRepository mariageRepository,
            InviteRepository inviteRepository,
            ProgrammeRepository programmeRepository) {
        this.mariageRepository = mariageRepository;
        this.inviteRepository = inviteRepository;
        this.programmeRepository = programmeRepository;
    }

    @Override
    public long getTotalInvites() {
        return inviteRepository.count();
    }

    @Override
    public int getTotalPersonnes() {
        return inviteRepository.sumNombrePersonnes();
    }

    @Override
    public long getTablesUtilisees() {
        return inviteRepository.countDistinctNumeroTable();
    }

    @Override
    public long getActivitesCount() {
        return programmeRepository.count();
    }

    @Override
    public Optional<java.time.LocalDate> getDateMariage() {
        return mariageRepository.findFirstByOrderByIdAsc()
                .map(Mariage::getDateMariage);
    }

    @Override
    public Optional<Mariage> getMariage() {
        return mariageRepository.findFirstByOrderByIdAsc();
    }
}