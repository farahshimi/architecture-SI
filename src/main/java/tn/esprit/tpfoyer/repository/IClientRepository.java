package tn.esprit.tpfoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Pageable;

import tn.esprit.tpfoyer.domain.Client;
import tn.esprit.tpfoyer.web.dto.TopClientDTO;

import java.util.List;
import java.util.Optional;

public interface IClientRepository
        extends JpaRepository<Client, Long> {

    // ATELIER 7
    Optional<Client> findByNomAndPrenom(
            String nom,
            String prenom
    );

    // ATELIER 9 - JPQL 4
    // Top 5 des clients ayant effectué
    // le plus de réservations

    @Query("""
            SELECT new tn.esprit.tpfoyer.web.dto.TopClientDTO(
                c.idClient,
                c.nom,
                c.prenom,
                COUNT(r.idReservation)
            )
            FROM Client c
            JOIN c.reservations r
            GROUP BY c.idClient, c.nom, c.prenom
            ORDER BY COUNT(r.idReservation) DESC,
                     c.idClient ASC
            """)
    List<TopClientDTO> findTopClients(
            Pageable pageable
    );
}