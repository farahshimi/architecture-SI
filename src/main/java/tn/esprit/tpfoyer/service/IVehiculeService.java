package tn.esprit.tpfoyer.service;

import tn.esprit.tpfoyer.domain.Vehicule;
import tn.esprit.tpfoyer.domain.CategorieVehicule;
import tn.esprit.tpfoyer.web.dto.VehiculeDTO;

import java.time.LocalDate;
import java.util.List;

public interface IVehiculeService {

    Vehicule create(Vehicule vehicule);

    Vehicule findById(Long id);

    List<Vehicule> findAll();

    Vehicule update(Long id, Vehicule vehicule);

    void deleteById(Long id);

    // ATELIER 7 - SERVICE 2
    VehiculeDTO affecterVehiculeAEquipement(
            Long idVehicule,
            Long idEquipement
    );

    // ATELIER 7 - SERVICE 3
    VehiculeDTO affecterMaintenanceAvehicule(
            String description,
            String immatriculation
    );

    // ATELIER 9 - JPQL 1
    List<VehiculeDTO> getVehiculesDisponibles(
            String ville,
            CategorieVehicule categorie,
            LocalDate dateDebut,
            LocalDate dateFin
    );
}