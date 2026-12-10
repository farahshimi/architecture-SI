package tn.esprit.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.tpfoyer.domain.Vehicule;
import tn.esprit.tpfoyer.domain.CategorieVehicule;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository
        extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByImmatriculation(
            String immatriculation
    );

    // ATELIER 9 - JPQL 1
    // Véhicules disponibles sans réservation chevauchante

    @Query("""
            SELECT v
            FROM Vehicule v
            JOIN v.agence a
            WHERE LOWER(a.ville) = LOWER(:ville)
            AND v.categorie = :categorie
            AND v.statut =
                tn.esprit.tpfoyer.domain.StatutVehicule.DISPONIBLE
            AND NOT EXISTS (
                SELECT r.idReservation
                FROM Reservation r
                WHERE r.vehicule = v
                AND r.statut IN (
                    tn.esprit.tpfoyer.domain.StatutReservation.CONFIRMEE,
                    tn.esprit.tpfoyer.domain.StatutReservation.EN_ATTENTE
                )
                AND r.dateDebut <= :dateFin
                AND r.dateFin >= :dateDebut
            )
            """)
    List<Vehicule> findVehiculesDisponibles(
            @Param("ville") String ville,
            @Param("categorie") CategorieVehicule categorie,
            @Param("dateDebut") LocalDate dateDebut,
            @Param("dateFin") LocalDate dateFin
    );
}