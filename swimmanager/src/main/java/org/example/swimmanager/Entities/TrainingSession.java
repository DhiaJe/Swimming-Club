package org.example.swimmanager.Entities;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Entity representing a swimming training session.
 * Accessible/modifiable by ADMIN and COACH roles.
 */
@Entity
@Table(name = "training_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class TrainingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Title / name of the session (e.g., "Entraînement endurance lundi")
     */
    @NotBlank(message = "Le titre de la séance est obligatoire")
    @Column(nullable = false)
    private String title;

    /**
     * Date of the training session
     */
    @NotNull(message = "La date de la séance est obligatoire")
    @Column(nullable = false)
    private LocalDate sessionDate;

    /**
     * Start time of the session
     */
    @NotNull(message = "L'heure de début est obligatoire")
    @Column(nullable = false)
    private LocalTime startTime;

    /**
     * End time of the session
     */
    @NotNull(message = "L'heure de fin est obligatoire")
    @Column(nullable = false)
    private LocalTime endTime;

    /**
     * Location / pool where the session takes place
     */
    @NotBlank(message = "Le lieu est obligatoire")
    @Column(nullable = false)
    private String location;

    /**
     * Target swimmer group (e.g., "Seniors", "Juniors", "U12").
     * Optional when the session is assigned to an individual swimmer.
     */
    @Column(nullable = true)
    private String groupName;

    // ── Individual Swimmer assignment (optional) ─────────────────────────────

    /**
     * ID of the individual swimmer this session is assigned to.
     * Null when the session targets a whole group.
     */
    @Column(nullable = true)
    private Long swimmerId;

    /**
     * Full name of the individual swimmer.
     * Null when the session targets a whole group.
     */
    @Column(nullable = true)
    private String swimmerName;

    /**
     * Coach responsible for the session
     */
    @NotBlank(message = "Le nom de l'entraîneur est obligatoire")
    @Column(nullable = false)
    private String coachName;

    /**
     * Maximum number of swimmers allowed in this session
     */
    @Positive(message = "La capacité maximale doit être un nombre positif")
    private Integer maxCapacity;

    /**
     * Optional notes or description for the session
     */
    @Column(length = 1000)
    private String notes;

    /**
     * Type of session: TECHNIQUE, ENDURANCE, VITESSE, RECUPERATION, COMPETITION
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionType sessionType;

    /**
     * Current status of the session
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.PLANIFIEE;
}
