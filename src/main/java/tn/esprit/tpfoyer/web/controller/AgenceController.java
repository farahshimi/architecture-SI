package tn.esprit.tpfoyer.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.tpfoyer.domain.Agence;
import tn.esprit.tpfoyer.service.IAgenceService;
import tn.esprit.tpfoyer.web.dto.AgenceResponseDTO;
import tn.esprit.tpfoyer.web.dto.ChiffreAffairesDTO;

import java.math.BigDecimal;
import java.util.List;

@Tag(name = "Agences", description = "API de gestion des agences")
@RestController
@RequestMapping("/api/agences")
@RequiredArgsConstructor
public class AgenceController {

    private final IAgenceService agenceService;

    // CREATE
    @Operation(summary = "Créer une agence")
    @ApiResponse(responseCode = "201", description = "Agence créée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Agence create(@RequestBody Agence agence) {
        return agenceService.create(agence);
    }

    // READ ONE
    @Operation(summary = "Consulter une agence par ID")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/{id}")
    public Agence findById(@PathVariable Long id) {
        return agenceService.findById(id);
    }

    // READ ALL
    @Operation(summary = "Lister toutes les agences")
    @ApiResponse(responseCode = "200", description = "Liste des agences")
    @GetMapping
    public List<Agence> findAll() {
        return agenceService.findAll();
    }

    // UPDATE
    @Operation(summary = "Modifier une agence")
    @ApiResponse(responseCode = "200", description = "Agence modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @PutMapping("/{id}")
    public Agence update(
            @PathVariable Long id,
            @RequestBody Agence agence) {

        return agenceService.update(id, agence);
    }

    // DELETE
    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204", description = "Agence supprimée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        agenceService.deleteById(id);
    }

    // ATELIER 9 - KEYWORD 3

    @Operation(
            summary = "Keyword 3 - Agences par montant de contrat",
            description = "Retourne les agences ayant au moins un contrat "
                    + "dont le montant total est supérieur au montant donné"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des agences récupérée avec succès"
    )
    @GetMapping("/par-montant")
    public List<AgenceResponseDTO> getAgencesByMontant(
            @RequestParam("montant") BigDecimal montant) {

        return agenceService.getAgencesByMontant(montant);
    }

    // ATELIER 9 - JPQL 2

    @Operation(
            summary = "JPQL 2 - Chiffre d'affaires par agence",
            description = "Calcule la somme des montants totaux "
                    + "des contrats pour chaque agence"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Chiffre d'affaires calculé avec succès"
    )
    @GetMapping("/chiffre-affaires")
    public List<ChiffreAffairesDTO> getChiffreAffairesParAgence() {

        return agenceService.getChiffreAffairesParAgence();
    }
}