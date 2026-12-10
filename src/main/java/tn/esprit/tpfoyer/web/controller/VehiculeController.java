package tn.esprit.tpfoyer.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.tpfoyer.domain.Vehicule;
import tn.esprit.tpfoyer.domain.CategorieVehicule;
import tn.esprit.tpfoyer.service.IVehiculeService;
import tn.esprit.tpfoyer.web.dto.VehiculeDTO;

import java.time.LocalDate;
import java.util.List;

@Tag(
        name = "Véhicules",
        description = "API de gestion des véhicules"
)
@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    // READ ALL
    @Operation(summary = "Lister tous les véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des véhicules")
    @GetMapping
    public List<Vehicule> findAll() {
        return vehiculeService.findAll();
    }

    // READ ONE
    @Operation(summary = "Consulter un véhicule par ID")
    @ApiResponse(responseCode = "200", description = "Véhicule trouvé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @GetMapping("/{id}")
    public Vehicule findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    // CREATE
    @Operation(summary = "Créer un véhicule")
    @ApiResponse(responseCode = "201", description = "Véhicule créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@RequestBody Vehicule vehicule) {
        return vehiculeService.create(vehicule);
    }

    // UPDATE
    @Operation(summary = "Modifier un véhicule")
    @ApiResponse(responseCode = "200", description = "Véhicule modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @PutMapping("/{id}")
    public Vehicule update(
            @PathVariable Long id,
            @RequestBody Vehicule vehicule) {

        return vehiculeService.update(id, vehicule);
    }

    // DELETE
    @Operation(summary = "Supprimer un véhicule")
    @ApiResponse(responseCode = "204", description = "Véhicule supprimé")
    @ApiResponse(responseCode = "404", description = "Véhicule introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    // ATELIER 7 - SERVICE 2

    @Operation(summary = "Affecter un véhicule à un équipement")
    @ApiResponse(responseCode = "200", description = "Affectation réussie")
    @ApiResponse(
            responseCode = "404",
            description = "Véhicule ou équipement introuvable"
    )
    @PutMapping("/{idVehicule}/affecter-equipement")
    public VehiculeDTO affecterVehiculeAEquipement(
            @PathVariable Long idVehicule,
            @RequestParam Long idEquipement) {

        return vehiculeService.affecterVehiculeAEquipement(
                idVehicule,
                idEquipement
        );
    }

    // ATELIER 7 - SERVICE 3

    @Operation(summary = "Affecter une maintenance à un véhicule")
    @ApiResponse(responseCode = "200", description = "Affectation réussie")
    @ApiResponse(
            responseCode = "400",
            description = "Maintenance ou véhicule introuvable"
    )
    @PutMapping("/affecter-maintenance")
    public VehiculeDTO affecterMaintenanceAvehicule(
            @RequestParam String description,
            @RequestParam String immatriculation) {

        return vehiculeService.affecterMaintenanceAvehicule(
                description,
                immatriculation
        );
    }

    // ATELIER 9 - JPQL 1

    @Operation(
            summary = "JPQL 1 - Rechercher les véhicules disponibles",
            description = "Retourne les véhicules disponibles selon "
                    + "la ville, la catégorie et la période demandée, "
                    + "sans réservation chevauchante"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des véhicules disponibles"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Paramètres invalides"
    )
    @GetMapping("/disponibles")
    public List<VehiculeDTO> getVehiculesDisponibles(
            @RequestParam("ville") String ville,

            @RequestParam("categorie")
            CategorieVehicule categorie,

            @RequestParam("dateDebut")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,

            @RequestParam("dateFin")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin) {

        return vehiculeService.getVehiculesDisponibles(
                ville,
                categorie,
                dateDebut,
                dateFin
        );
    }
}