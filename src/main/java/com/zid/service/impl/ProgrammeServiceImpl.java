package com.zid.service.impl;

import com.zid.entity.Programme;
import com.zid.repository.ProgrammeRepository;
import com.zid.service.ProgrammeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service de gestion du programme du mariage.
 */
@Service
@Transactional
public class ProgrammeServiceImpl implements ProgrammeService {

    private final ProgrammeRepository programmeRepository;

    public ProgrammeServiceImpl(ProgrammeRepository programmeRepository) {
        this.programmeRepository = programmeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Programme> getAllProgramme() {
        return programmeRepository.findAllByOrderByOrdreAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Programme> getProgrammeById(Long id) {
        return programmeRepository.findById(id);
    }

    @Override
    public Programme createProgramme(Programme programme) {
        // Si l'ordre n'est pas défini, l'assigner à la fin
        if (programme.getOrdre() == null) {
            int nextOrdre = programmeRepository.findFirstByOrderByOrdreDesc()
                    .map(p -> p.getOrdre() + 1)
                    .orElse(1);
            programme.setOrdre(nextOrdre);
        } else {
            // Décaler les ordres existants pour faire de la place
            if (programmeRepository.existsByOrdre(programme.getOrdre())) {
                programmeRepository.shiftOrdresFrom(programme.getOrdre());
            }
        }
        return programmeRepository.save(programme);
    }

    @Override
    public Programme updateProgramme(Long id, Programme programme) {
        Programme existing = programmeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activité non trouvée avec l'ID: " + id));

        // Si l'ordre change, gérer le décalage
        if (!existing.getOrdre().equals(programme.getOrdre())) {
            int oldOrdre = existing.getOrdre();
            int newOrdre = programme.getOrdre();

            if (programmeRepository.existsByOrdre(newOrdre)) {
                // Décaler les éléments entre oldOrdre et newOrdre
                if (newOrdre > oldOrdre) {
                    // On descend : décaler vers le haut (ordre - 1) les éléments entre oldOrdre+1
                    // et newOrdre
                    programmeRepository.shiftOrdresBetween(oldOrdre + 1, newOrdre, -1);
                } else {
                    // On monte : décaler vers le bas (ordre + 1) les éléments entre newOrdre et
                    // oldOrdre-1
                    programmeRepository.shiftOrdresBetween(newOrdre, oldOrdre - 1, 1);
                }
            }
            existing.setOrdre(newOrdre);
        }

        existing.setHeure(programme.getHeure());
        existing.setActivite(programme.getActivite());
        existing.setDescription(programme.getDescription());

        return programmeRepository.save(existing);
    }

    @Override
    public void deleteProgramme(Long id) {
        Programme existing = programmeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activité non trouvée avec l'ID: " + id));

        int ordre = existing.getOrdre();
        programmeRepository.deleteById(id);

        // Décaler les ordres supérieurs vers le bas
        programmeRepository.shiftOrdresFrom(ordre + 1);
    }

    @Override
    public Programme monterOrdre(Long id) {
        Programme current = programmeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activité non trouvée avec l'ID: " + id));

        int currentOrdre = current.getOrdre();

        // Trouver l'activité précédente (ordre immédiatement inférieur)
        Optional<Programme> previous = programmeRepository.findByOrdre(currentOrdre - 1);

        if (previous.isEmpty()) {
            throw new IllegalStateException("Cette activité est déjà en première position");
        }

        Programme prev = previous.get();

        // Échanger les ordres
        current.setOrdre(prev.getOrdre());
        prev.setOrdre(currentOrdre);

        programmeRepository.save(current);
        programmeRepository.save(prev);

        return current;
    }

    @Override
    public Programme descendreOrdre(Long id) {
        Programme current = programmeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Activité non trouvée avec l'ID: " + id));

        int currentOrdre = current.getOrdre();

        // Trouver l'activité suivante (ordre immédiatement supérieur)
        Optional<Programme> next = programmeRepository.findByOrdre(currentOrdre + 1);

        if (next.isEmpty()) {
            throw new IllegalStateException("Cette activité est déjà en dernière position");
        }

        Programme nxt = next.get();

        // Échanger les ordres
        current.setOrdre(nxt.getOrdre());
        nxt.setOrdre(currentOrdre);

        programmeRepository.save(current);
        programmeRepository.save(nxt);

        return current;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByOrdre(Integer ordre) {
        return programmeRepository.existsByOrdre(ordre);
    }

    @Override
    @Transactional(readOnly = true)
    public int getNextOrdre() {
        return programmeRepository.findFirstByOrderByOrdreDesc()
                .map(p -> p.getOrdre() + 1)
                .orElse(1);
    }

    @Override
    public void reordonnerSequentiel() {
        List<Programme> all = programmeRepository.findAllByOrderByOrdreAsc();
        for (int i = 0; i < all.size(); i++) {
            Programme p = all.get(i);
            p.setOrdre(i + 1);
            programmeRepository.save(p);
        }
    }
}
