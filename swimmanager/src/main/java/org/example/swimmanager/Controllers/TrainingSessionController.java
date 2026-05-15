package org.example.swimmanager.Controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.swimmanager.Entities.SessionStatus;
import org.example.swimmanager.Entities.SessionType;
import org.example.swimmanager.Entities.TrainingSession;
import org.example.swimmanager.Services.ITrainingSessionService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Access: ADMIN and COACH roles.
 * Base URL: /api/training-sessions
 * Swagger UI: http://localhost:8080/swagger-ui.html
 */
@RestController
@RequestMapping("/api/training-sessions")
@RequiredArgsConstructor
@Tag(name = "Training Sessions", description = "CRUD des séances d'entraînement – accessible par Admin et Coach")
public class TrainingSessionController {

    private final ITrainingSessionService trainingSessionService;

    // ═══════════════════════════════════════════════════════════════════════
    //  POST – Create a new training session  (US 3.1)
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(
        summary = "Créer une séance d'entraînement",
        description = "Permet à un ADMIN ou COACH de créer une nouvelle séance d'entraînement. " +
                      "(US 3.1)"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Séance créée avec succès",
            content = @Content(schema = @Schema(implementation = TrainingSession.class))),
        @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PostMapping
    public ResponseEntity<TrainingSession> createSession(
            @Valid @RequestBody TrainingSession session) {
        TrainingSession created = trainingSessionService.createSession(session);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Retrieve all sessions  (US 3.4)
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(
        summary = "Lister toutes les séances",
        description = "Retourne la liste complète de toutes les séances d'entraînement. (US 3.4)"
    )
    @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    @GetMapping
    public ResponseEntity<List<TrainingSession>> getAllSessions() {
        return ResponseEntity.ok(trainingSessionService.getAllSessions());
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Retrieve session by ID
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(summary = "Obtenir une séance par ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Séance trouvée"),
        @ApiResponse(responseCode = "404", description = "Séance introuvable")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TrainingSession> getSessionById(
            @Parameter(description = "ID de la séance") @PathVariable Long id) {
        return ResponseEntity.ok(trainingSessionService.getSessionById(id));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Search sessions  (US 3.7)
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(
        summary = "Rechercher des séances",
        description = "Recherche par mot-clé dans le titre, le groupe ou le nom de l'entraîneur. " +
                      "(US 3.7)"
    )
    @GetMapping("/search")
    public ResponseEntity<List<TrainingSession>> searchSessions(
            @Parameter(description = "Mot-clé de recherche")
            @RequestParam String keyword) {
        return ResponseEntity.ok(trainingSessionService.searchSessions(keyword));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Filter by coach
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(summary = "Filtrer par entraîneur")
    @GetMapping("/coach/{coachName}")
    public ResponseEntity<List<TrainingSession>> getByCoach(
            @Parameter(description = "Nom de l'entraîneur") @PathVariable String coachName) {
        return ResponseEntity.ok(trainingSessionService.getSessionsByCoach(coachName));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Filter by group
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(summary = "Filtrer par groupe de nageurs")
    @GetMapping("/group/{groupName}")
    public ResponseEntity<List<TrainingSession>> getByGroup(
            @Parameter(description = "Nom du groupe") @PathVariable String groupName) {
        return ResponseEntity.ok(trainingSessionService.getSessionsByGroup(groupName));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Filter by swimmer
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(summary = "Filtrer par ID de nageur")
    @GetMapping("/swimmer-id/{swimmerId}")
    public ResponseEntity<List<TrainingSession>> getBySwimmerId(
            @Parameter(description = "ID du nageur") @PathVariable Long swimmerId) {
        return ResponseEntity.ok(trainingSessionService.getSessionsBySwimmerId(swimmerId));
    }

    @Operation(summary = "Filtrer par nom de nageur")
    @GetMapping("/swimmer-name/{swimmerName}")
    public ResponseEntity<List<TrainingSession>> getBySwimmerName(
            @Parameter(description = "Nom du nageur") @PathVariable String swimmerName) {
        return ResponseEntity.ok(trainingSessionService.getSessionsBySwimmerName(swimmerName));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Filter by date
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(summary = "Filtrer par date", description = "Format de date: yyyy-MM-dd")
    @GetMapping("/date/{date}")
    public ResponseEntity<List<TrainingSession>> getByDate(
            @Parameter(description = "Date (yyyy-MM-dd)")
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(trainingSessionService.getSessionsByDate(date));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Filter by date range
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(summary = "Filtrer par plage de dates")
    @GetMapping("/date-range")
    public ResponseEntity<List<TrainingSession>> getByDateRange(
            @Parameter(description = "Date début (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @Parameter(description = "Date fin (yyyy-MM-dd)")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(trainingSessionService.getSessionsByDateRange(start, end));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Filter by status
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(summary = "Filtrer par statut", description = "Valeurs: PLANIFIEE, EN_COURS, TERMINEE, ANNULEE")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<TrainingSession>> getByStatus(
            @Parameter(description = "Statut de la séance") @PathVariable SessionStatus status) {
        return ResponseEntity.ok(trainingSessionService.getSessionsByStatus(status));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  GET – Filter by session type
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(summary = "Filtrer par type de séance",
               description = "Valeurs: TECHNIQUE, ENDURANCE, VITESSE, RECUPERATION, COMPETITION")
    @GetMapping("/type/{sessionType}")
    public ResponseEntity<List<TrainingSession>> getByType(
            @Parameter(description = "Type de séance") @PathVariable SessionType sessionType) {
        return ResponseEntity.ok(trainingSessionService.getSessionsByType(sessionType));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  PUT – Update a training session  (US 3.2)
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(
        summary = "Modifier une séance d'entraînement",
        description = "Permet à un ADMIN ou COACH de modifier une séance existante. (US 3.2)"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Séance mise à jour"),
        @ApiResponse(responseCode = "404", description = "Séance introuvable"),
        @ApiResponse(responseCode = "400", description = "Données invalides")
    })
    @PutMapping("/{id}")
    public ResponseEntity<TrainingSession> updateSession(
            @Parameter(description = "ID de la séance à modifier") @PathVariable Long id,
            @Valid @RequestBody TrainingSession session) {
        return ResponseEntity.ok(trainingSessionService.updateSession(id, session));
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  DELETE – Delete a training session  (US 3.3)
    // ═══════════════════════════════════════════════════════════════════════
    @Operation(
        summary = "Supprimer une séance d'entraînement",
        description = "Permet à un ADMIN ou COACH de supprimer une séance. (US 3.3)"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Séance supprimée"),
        @ApiResponse(responseCode = "404", description = "Séance introuvable")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSession(
            @Parameter(description = "ID de la séance à supprimer") @PathVariable Long id) {
        trainingSessionService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }
}
