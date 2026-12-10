package tn.esprit.tpfoyer.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.tpfoyer.domain.Vehicule;
import tn.esprit.tpfoyer.domain.Equipement;
import tn.esprit.tpfoyer.domain.Maintenance;
import tn.esprit.tpfoyer.domain.CategorieVehicule;

import tn.esprit.tpfoyer.exception.ResourceNotFoundException;

import tn.esprit.tpfoyer.repository.IVehiculeRepository;
import tn.esprit.tpfoyer.repository.IEquipementRepository;
import tn.esprit.tpfoyer.repository.IMaintenanceRepository;

import tn.esprit.tpfoyer.web.dto.VehiculeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeServiceImpl implements IVehiculeService {

    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;

    // CRUD - CREATE
    @Override
    public Vehicule create(Vehicule vehicule) {

        if (vehicule.getIdVehicule() != null) {
            throw new IllegalArgumentException(
                    "Un nouveau véhicule ne doit pas avoir d'identifiant"
            );
        }

        verifierVehicule(vehicule);
        return vehiculeRepository.save(vehicule);
    }

    // CRUD - READ ONE
    @Override
    public Vehicule findById(Long id) {

        return vehiculeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Vehicule", id)
                );
    }

    // CRUD - READ ALL
    @Override
    public List<Vehicule> findAll() {
        return vehiculeRepository.findAll();
    }

    // CRUD - UPDATE
    @Override
    public Vehicule update(Long id, Vehicule vehicule) {

        Vehicule existant = findById(id);

        verifierVehicule(vehicule);

        existant.setImmatriculation(vehicule.getImmatriculation());
        existant.setMarque(vehicule.getMarque());
        existant.setModele(vehicule.getModele());
        existant.setCategorie(vehicule.getCategorie());
        existant.setTarifJournalier(vehicule.getTarifJournalier());
        existant.setStatut(vehicule.getStatut());

        return vehiculeRepository.save(existant);
    }

    // CRUD - DELETE
    @Override
    public void deleteById(Long id) {

        if (!vehiculeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vehicule", id);
        }

        vehiculeRepository.deleteById(id);
    }

    // ATELIER 7 - SERVICE 2
    // Affecter un véhicule à un équipement

    @Override
    @Transactional
    public VehiculeDTO affecterVehiculeAEquipement(
            Long idVehicule,
            Long idEquipement) {

        Vehicule vehicule = findById(idVehicule);

        Equipement equipement = equipementRepository
                .findById(idEquipement)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Equipement", idEquipement
                        )
                );

        if (vehicule.getEquipements() == null) {
            vehicule.setEquipements(new ArrayList<>());
        }

        boolean dejaAffecte = vehicule.getEquipements()
                .stream()
                .anyMatch(e ->
                        e.getIdEquipement().equals(idEquipement)
                );

        if (!dejaAffecte) {
            vehicule.getEquipements().add(equipement);
        }

        Vehicule saved = vehiculeRepository.save(vehicule);

        return convertirEnDTO(saved);
    }

    // ATELIER 7 - SERVICE 3
    // Affecter une maintenance à un véhicule

    @Override
    @Transactional
    public VehiculeDTO affecterMaintenanceAvehicule(
            String description,
            String immatriculation) {

        Maintenance maintenance = maintenanceRepository
                .findFirstByDescription(description)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Maintenance introuvable : " + description
                        )
                );

        Vehicule vehicule = vehiculeRepository
                .findByImmatriculation(immatriculation)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Véhicule introuvable : " + immatriculation
                        )
                );

        maintenance.setVehicule(vehicule);

        maintenanceRepository.save(maintenance);

        return convertirEnDTO(vehicule);
    }

    // ATELIER 9 - JPQL 1
    // Rechercher les véhicules disponibles

    @Override
    @Transactional(readOnly = true)
    public List<VehiculeDTO> getVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin) {

        if (dateDebut == null || dateFin == null ||
                dateDebut.isAfter(dateFin)) {

            throw new IllegalArgumentException(
                    "Intervalle de dates invalide"
            );
        }

        if (ville == null || ville.isBlank()) {
            throw new IllegalArgumentException(
                    "La ville est obligatoire"
            );
        }

        return vehiculeRepository
                .findVehiculesDisponibles(
                        ville.trim(),
                        categorie,
                        dateDebut,
                        dateFin
                )
                .stream()
                .map(this::convertirEnDTO)
                .toList();
    }

    // CONVERSION DTO

    private VehiculeDTO convertirEnDTO(Vehicule vehicule) {

        List<Long> idsEquipements =
                vehicule.getEquipements() == null
                        ? new ArrayList<>()
                        : vehicule.getEquipements()
                        .stream()
                        .map(Equipement::getIdEquipement)
                        .toList();

        return new VehiculeDTO(
                vehicule.getIdVehicule(),
                vehicule.getImmatriculation(),
                vehicule.getMarque(),
                vehicule.getModele(),
                vehicule.getCategorie().name(),
                vehicule.getTarifJournalier(),
                vehicule.getStatut().name(),
                idsEquipements
        );
    }

    // VALIDATION

    private void verifierVehicule(Vehicule vehicule) {

        if (vehicule.getImmatriculation() == null ||
                vehicule.getImmatriculation().isBlank()) {

            throw new IllegalArgumentException(
                    "L'immatriculation est obligatoire"
            );
        }

        if (vehicule.getMarque() == null ||
                vehicule.getMarque().isBlank()) {

            throw new IllegalArgumentException(
                    "La marque est obligatoire"
            );
        }

        if (vehicule.getModele() == null ||
                vehicule.getModele().isBlank()) {

            throw new IllegalArgumentException(
                    "Le modèle est obligatoire"
            );
        }

        if (vehicule.getCategorie() == null) {
            throw new IllegalArgumentException(
                    "La catégorie est obligatoire"
            );
        }

        if (vehicule.getStatut() == null) {
            throw new IllegalArgumentException(
                    "Le statut est obligatoire"
            );
        }

        if (vehicule.getTarifJournalier() == null ||
                vehicule.getTarifJournalier()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Le tarif journalier doit être positif ou nul"
            );
        }
    }
}