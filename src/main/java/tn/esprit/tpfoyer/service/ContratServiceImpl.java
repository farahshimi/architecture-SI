package tn.esprit.tpfoyer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.tpfoyer.domain.Contrat;
import tn.esprit.tpfoyer.domain.Paiement;
import tn.esprit.tpfoyer.domain.Reservation;
import tn.esprit.tpfoyer.exception.ResourceNotFoundException;

import tn.esprit.tpfoyer.repository.IContratRepository;
import tn.esprit.tpfoyer.repository.IReservationRepository;

import tn.esprit.tpfoyer.web.dto.ContratDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ContratServiceImpl implements IContratService {

    private final IContratRepository contratRepository;
    private final IReservationRepository reservationRepository;

    // CREATE
    @Override
    @Transactional
    public Contrat create(Contrat contrat) {

        if (contrat.getIdContrat() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau contrat ne doit pas avoir d'identifiant"
            );
        }

        verifierMontant(contrat);

        if (contrat.getPaiements() != null) {
            for (Paiement paiement : contrat.getPaiements()) {
                paiement.setContrat(contrat);
            }
        }

        return contratRepository.save(contrat);
    }

    // READ ONE
    @Override
    public Contrat findById(Long id) {

        return contratRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Contrat", id)
                );
    }

    // READ ALL
    @Override
    public List<Contrat> findAll() {
        return contratRepository.findAll();
    }

    // UPDATE
    @Override
    @Transactional
    public Contrat update(Long id, Contrat contrat) {

        Contrat existant = findById(id);

        verifierMontant(contrat);

        existant.setDateSignature(contrat.getDateSignature());
        existant.setMontantTotal(contrat.getMontantTotal());
        existant.setValide(contrat.isValide());
        existant.setReservation(contrat.getReservation());
        existant.setClient(contrat.getClient());

        return contratRepository.save(existant);
    }

    // DELETE WITH CASCADE
    @Override
    @Transactional
    public void deleteById(Long id) {

        Contrat contrat = findById(id);

        if (contrat.getPaiements() != null) {
            contrat.getPaiements().clear();
        }

        contratRepository.flush();
        contratRepository.delete(contrat);
    }

    // ATELIER 7 - SERVICE 4
    // Affecter un contrat à une réservation

    @Override
    @Transactional
    public ContratDTO affecterContratAReservation(
            LocalDate dateSignature,
            LocalDate dateDebut,
            LocalDate dateFin) {

        Reservation reservation = reservationRepository
                .findFirstByDateDebutAndDateFin(dateDebut, dateFin)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Aucune réservation trouvée pour ces dates"
                        )
                );

        if (reservation.getContrat() != null) {
            throw new IllegalArgumentException(
                    "Cette réservation possède déjà un contrat"
            );
        }

        Contrat contrat = contratRepository
                .findFirstByDateSignatureAndReservationIsNull(
                        dateSignature
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Aucun contrat disponible pour cette date de signature"
                        )
                );

        contrat.setReservation(reservation);
        contrat.setClient(reservation.getClient());

        Contrat saved = contratRepository.save(contrat);

        return convertirEnDTO(saved);
    }

    // ATELIER 9 - KEYWORD 1
    // Contrats par nom et prénom du client

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> getContratsByClient(
            String nom,
            String prenom) {

        return contratRepository
                .findByClient_NomAndClient_Prenom(nom, prenom)
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }

    // ATELIER 9 - JPQL 3
    // Contrats expirant dans les N prochaines heures

    @Override
    @Transactional(readOnly = true)
    public List<ContratDTO> getContratsExpirantDansNHeures(
            int heures) {

        if (heures <= 0) {
            throw new IllegalArgumentException(
                    "Le nombre d'heures doit être supérieur à zéro"
            );
        }

        LocalDateTime maintenant =
                LocalDateTime.now(ZoneId.of("Africa/Tunis"));

        LocalDateTime limite =
                maintenant.plusHours(heures);

        // Expiration à minuit après le dernier jour
        // de la réservation

        return contratRepository
                .findContratsExpirantDansNHeures(
                        maintenant.toLocalDate(),
                        limite.toLocalDate()
                )
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }

    // CONVERSION DTO

    private ContratDTO convertirEnDTO(Contrat contrat) {

        return new ContratDTO(
                contrat.getIdContrat(),
                contrat.getDateSignature(),
                contrat.getMontantTotal(),
                contrat.isValide(),
                contrat.getReservation() != null
                        ? contrat.getReservation().getIdReservation()
                        : null,
                contrat.getClient() != null
                        ? contrat.getClient().getIdClient()
                        : null
        );
    }

    // VALIDATION

    private void verifierMontant(Contrat contrat) {

        if (contrat.getMontantTotal() == null ||
                contrat.getMontantTotal()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Le montant total doit être positif ou nul"
            );
        }
    }
}