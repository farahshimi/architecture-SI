package tn.esprit.tpfoyer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.tpfoyer.domain.Agence;
import tn.esprit.tpfoyer.exception.ResourceNotFoundException;
import tn.esprit.tpfoyer.repository.IAgenceRepository;
import tn.esprit.tpfoyer.web.dto.AgenceResponseDTO;
import tn.esprit.tpfoyer.web.dto.ChiffreAffairesDTO;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AgenceServiceImpl implements IAgenceService {

    private final IAgenceRepository agenceRepository;

    // CREATE
    @Override
    public Agence create(Agence agence) {

        if (agence.getIdAgence() != null) {
            throw new IllegalArgumentException(
                    "Une nouvelle agence ne doit pas avoir d'identifiant"
            );
        }

        verifierAgence(agence);
        return agenceRepository.save(agence);
    }

    // READ ONE
    @Override
    public Agence findById(Long id) {

        return agenceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Agence", id)
                );
    }

    // READ ALL
    @Override
    public List<Agence> findAll() {
        return agenceRepository.findAll();
    }

    // UPDATE
    @Override
    public Agence update(Long id, Agence agence) {

        Agence existante = findById(id);

        verifierAgence(agence);

        existante.setNom(agence.getNom());
        existante.setVille(agence.getVille());
        existante.setAdresse(agence.getAdresse());
        existante.setTelephone(agence.getTelephone());

        return agenceRepository.save(existante);
    }

    // DELETE
    @Override
    public void deleteById(Long id) {

        if (!agenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Agence", id);
        }

        agenceRepository.deleteById(id);
    }

    // ATELIER 9 - KEYWORD 3
    @Override
    @Transactional(readOnly = true)
    public List<AgenceResponseDTO> getAgencesByMontant(
            BigDecimal montant) {

        return agenceRepository
                .findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
                        montant
                )
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }

    // ATELIER 9 - JPQL 2
    // Calculer le chiffre d'affaires par agence

    @Override
    @Transactional(readOnly = true)
    public List<ChiffreAffairesDTO> getChiffreAffairesParAgence() {

        List<ChiffreAffairesDTO> resultats =
                agenceRepository.getChiffreAffairesParAgence();

        for (ChiffreAffairesDTO dto : resultats) {

            if (dto.getChiffreAffaires() == null) {
                dto.setChiffreAffaires(BigDecimal.ZERO);
            }
        }

        return resultats;
    }

    // CONVERSION DTO
    private AgenceResponseDTO convertirEnDTO(Agence agence) {

        return new AgenceResponseDTO(
                agence.getIdAgence(),
                agence.getNom(),
                agence.getVille(),
                agence.getAdresse(),
                agence.getTelephone()
        );
    }

    // VALIDATION
    private void verifierAgence(Agence agence) {

        if (agence.getNom() == null ||
                agence.getNom().isBlank()) {

            throw new IllegalArgumentException(
                    "Le nom de l'agence est obligatoire"
            );
        }
    }
}