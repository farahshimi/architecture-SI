package tn.esprit.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.esprit.tpfoyer.domain.Agence;
import tn.esprit.tpfoyer.web.dto.ChiffreAffairesDTO;

import java.math.BigDecimal;
import java.util.List;

public interface IAgenceRepository
        extends JpaRepository<Agence, Long> {

    // ATELIER 9 - KEYWORD 3
    List<Agence> findDistinctByVehicules_Reservations_Contrat_MontantTotalGreaterThan(
            BigDecimal montant
    );

    // ATELIER 9 - JPQL 2
    // Calculer le chiffre d'affaires par agence

    @Query("""
            SELECT new tn.esprit.tpfoyer.web.dto.ChiffreAffairesDTO(
                a.idAgence,
                a.nom,
                SUM(c.montantTotal)
            )
            FROM Agence a
            LEFT JOIN a.vehicules v
            LEFT JOIN v.reservations r
            LEFT JOIN r.contrat c
            GROUP BY a.idAgence, a.nom
            ORDER BY a.nom
            """)
    List<ChiffreAffairesDTO> getChiffreAffairesParAgence();
}