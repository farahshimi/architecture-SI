package tn.esprit.tpfoyer.web.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import tn.esprit.tpfoyer.domain.Contrat;
import tn.esprit.tpfoyer.service.IContratService;
import tn.esprit.tpfoyer.web.dto.ContratDTO;

import java.time.LocalDate;
import java.util.List;

@Tag(
        name = "Contrats",
        description = "API de gestion des contrats"
)
@RestController
@RequestMapping("/api/contrats")
@RequiredArgsConstructor
public class ContratController {

    private final IContratService contratService;

    // CREATE
    @Operation(
            summary = "Créer un contrat",
            description = "Enregistre un nouveau contrat"
    )
    @ApiResponse(responseCode = "201", description = "Contrat créé")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Contrat create(@RequestBody Contrat contrat) {

        return contratService.create(contrat);
    }

    // READ ONE
    @Operation(
            summary = "Rechercher un contrat par ID",
            description = "Retourne un contrat à partir de son identifiant"
    )
    @ApiResponse(responseCode = "200", description = "Contrat trouvé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @GetMapping("/{id}")
    public Contrat findById(@PathVariable Long id) {

        return contratService.findById(id);
    }

    // READ ALL
    @Operation(
            summary = "Lister tous les contrats",
            description = "Retourne la liste de tous les contrats enregistrés"
    )
    @ApiResponse(responseCode = "200", description = "Liste des contrats")
    @GetMapping
    public List<Contrat> findAll() {

        return contratService.findAll();
    }

    // UPDATE
    @Operation(
            summary = "Modifier un contrat",
            description = "Met à jour un contrat existant"
    )
    @ApiResponse(responseCode = "200", description = "Contrat modifié")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @PutMapping("/{id}")
    public Contrat update(
            @PathVariable Long id,
            @RequestBody Contrat contrat) {

        return contratService.update(id, contrat);
    }

    // DELETE
    @Operation(
            summary = "Supprimer un contrat",
            description = "Supprime un contrat à partir de son identifiant"
    )
    @ApiResponse(responseCode = "204", description = "Contrat supprimé")
    @ApiResponse(responseCode = "404", description = "Contrat introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {

        contratService.deleteById(id);
    }

    // ATELIER 7 - SERVICE 4

    @Operation(
            summary = "Affecter un contrat à une réservation",
            description = "Associe un contrat existant à une réservation selon les dates"
    )
    @ApiResponse(responseCode = "200", description = "Affectation réussie")
    @ApiResponse(
            responseCode = "400",
            description = "Contrat ou réservation introuvable"
    )
    @PutMapping("/affecter-reservation")
    public ContratDTO affecterContratAReservation(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateSignature,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateDebut,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateFin) {

        return contratService.affecterContratAReservation(
                dateSignature,
                dateDebut,
                dateFin
        );
    }

    // ATELIER 9 - KEYWORD 1

    @Operation(
            summary = "Keyword 1 - Rechercher les contrats d'un client",
            description = "Retourne la liste des contrats d'un client selon son nom et son prénom"
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des contrats récupérée avec succès"
    )
    @GetMapping("/par-client")
    public List<ContratDTO> getContratsByClient(
            @RequestParam("nom") String nom,
            @RequestParam("prenom") String prenom) {

        return contratService.getContratsByClient(nom, prenom);
    }

    // ATELIER 9 - JPQL 3

    @Operation(
            summary = "JPQL 3 - Contrats expirant dans N heures",
            description = "Retourne les contrats expirant dans les "
                    + "N prochaines heures. Expiration à minuit après "
                    + "le dernier jour de réservation."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Liste des contrats récupérée avec succès"
    )
    @ApiResponse(
            responseCode = "400",
            description = "Nombre d'heures invalide"
    )
    @GetMapping("/expirant")
    public List<ContratDTO> getContratsExpirantDansNHeures(
            @RequestParam("heures") int heures) {

        return contratService.getContratsExpirantDansNHeures(
                heures
        );
    }
}