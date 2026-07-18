package com.zid.service.impl;

import com.zid.entity.Mariage;
import com.zid.repository.MariageRepository;
import com.zid.service.MariageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implémentation du service de gestion du mariage.
 */
@Service
@Transactional
public class MariageServiceImpl implements MariageService {

    private final MariageRepository mariageRepository;

    public MariageServiceImpl(MariageRepository mariageRepository) {
        this.mariageRepository = mariageRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Mariage> getMariageActif() {
        return mariageRepository.findFirstByOrderByIdAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Mariage> getAllMariages() {
        return mariageRepository.findAllByOrderByIdAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Mariage> getMariageById(Long id) {
        return mariageRepository.findById(id);
    }

    @Override
    public Mariage saveMariage(Mariage mariage) {
        // Si pas d'ID, c'est une création
        if (mariage.getId() == null) {
            // Vérifier s'il existe déjà un mariage (un seul actif)
            if (mariageRepository.existsByIdIsNotNull()) {
                throw new IllegalStateException(
                        "Un mariage existe déjà. Veuillez le modifier ou le supprimer avant d'en créer un nouveau.");
            }
        } else {
            // C'est une mise à jour, vérifier que l'ID existe
            if (!mariageRepository.existsById(mariage.getId())) {
                throw new IllegalArgumentException("Mariage non trouvé avec l'ID: " + mariage.getId());
            }
        }
        return mariageRepository.save(mariage);
    }

    @Override
    public void deleteMariage(Long id) {
        if (!mariageRepository.existsById(id)) {
            throw new IllegalArgumentException("Mariage non trouvé avec l'ID: " + id);
        }
        mariageRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsMariage() {
        return mariageRepository.existsByIdIsNotNull();
    }
}
