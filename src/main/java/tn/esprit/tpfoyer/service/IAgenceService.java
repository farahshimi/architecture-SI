package tn.esprit.tpfoyer.service;

import tn.esprit.tpfoyer.domain.Agence;
import tn.esprit.tpfoyer.web.dto.AgenceResponseDTO;
import tn.esprit.tpfoyer.web.dto.ChiffreAffairesDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceService {

    Agence create(Agence agence);

    Agence findById(Long id);

    List<Agence> findAll();

    Agence update(Long id, Agence agence);

    void deleteById(Long id);

    // ATELIER 9 - KEYWORD 3
    List<AgenceResponseDTO> getAgencesByMontant(
            BigDecimal montant
    );

    // ATELIER 9 - JPQL 2
    List<ChiffreAffairesDTO> getChiffreAffairesParAgence();
}