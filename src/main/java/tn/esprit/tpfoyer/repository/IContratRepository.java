package tn.esprit.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.tpfoyer.domain.Contrat;

import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

public interface IContratRepository
        extends JpaRepository<Contrat, Long> {

    // ATELIER 7 - SERVICE 4
    Optional<Contrat> findFirstByDateSignatureAndReservationIsNull(
            LocalDate dateSignature
    );

    // ATELIER 8 - SCHEDULER
    List<Contrat> findByReservation_DateFinBetween(
            LocalDate debut,
            LocalDate fin
    );

    // ATELIER 9 - KEYWORD 1
    List<Contrat> findByClient_NomAndClient_Prenom(
            String nom,
            String prenom
    );

    // ATELIER 9 - JPQL 3
    // Contrats expirant dans les N prochaines heures

    @Query("""
            SELECT c
            FROM Contrat c
            JOIN c.reservation r
            WHERE r.dateFin >= :aujourdhui
            AND r.dateFin < :dateLimite
            ORDER BY r.dateFin ASC
            """)
    List<Contrat> findContratsExpirantDansNHeures(
            @Param("aujourdhui") LocalDate aujourdhui,
            @Param("dateLimite") LocalDate dateLimite
    );
}