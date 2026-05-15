package org.example.swimmanager;

import org.example.swimmanager.Entities.SessionStatus;
import org.example.swimmanager.Entities.SessionType;
import org.example.swimmanager.Entities.TrainingSession;
import org.example.swimmanager.Repositories.TrainingSessionRepo;
import org.example.swimmanager.Services.TrainingSessionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TrainingSessionServiceImpl.
 * Covers US 3.1 (Create), 3.2 (Update), 3.3 (Delete), 3.4 (Read).
 */
@ExtendWith(MockitoExtension.class)
class TrainingSessionServiceTest {

    @Mock
    private TrainingSessionRepo trainingSessionRepo;

    @InjectMocks
    private TrainingSessionServiceImpl trainingSessionService;

    private TrainingSession session;

    @BeforeEach
    void setUp() {
        session = new TrainingSession();
        session.setId(1L);
        session.setTitle("Entraînement Endurance Lundi");
        session.setSessionDate(LocalDate.now().plusDays(1));
        session.setStartTime(LocalTime.of(8, 0));
        session.setEndTime(LocalTime.of(10, 0));
        session.setLocation("Piscine Olympique Tunis");
        session.setGroupName("Seniors");
        session.setCoachName("Ahmed Ben Ali");
        session.setMaxCapacity(20);
        session.setSessionType(SessionType.ENDURANCE);
        session.setStatus(SessionStatus.PLANIFIEE);
    }

    // ── US 3.1 – Créer une séance ────────────────────────────────────────

    @Test
    @DisplayName("US 3.1 – Créer une séance avec des données valides")
    void testCreateSession_Success() {
        when(trainingSessionRepo.save(session)).thenReturn(session);

        TrainingSession result = trainingSessionService.createSession(session);

        assertThat(result).isNotNull();
        assertThat(result.getTitle()).isEqualTo("Entraînement Endurance Lundi");
        assertThat(result.getCoachName()).isEqualTo("Ahmed Ben Ali");
        verify(trainingSessionRepo, times(1)).save(session);
    }

    @Test
    @DisplayName("US 3.1 – Erreur si heure début >= heure fin")
    void testCreateSession_InvalidTime() {
        session.setStartTime(LocalTime.of(11, 0));
        session.setEndTime(LocalTime.of(9, 0));

        assertThatThrownBy(() -> trainingSessionService.createSession(session))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("avant l'heure de fin");

        verify(trainingSessionRepo, never()).save(any());
    }

    // ── US 3.4 – Consulter toutes les séances ───────────────────────────

    @Test
    @DisplayName("US 3.4 – Lister toutes les séances")
    void testGetAllSessions() {
        when(trainingSessionRepo.findAll()).thenReturn(List.of(session));

        List<TrainingSession> result = trainingSessionService.getAllSessions();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getGroupName()).isEqualTo("Seniors");
        verify(trainingSessionRepo, times(1)).findAll();
    }

    @Test
    @DisplayName("Obtenir une séance par ID existant")
    void testGetById_Found() {
        when(trainingSessionRepo.findById(1L)).thenReturn(Optional.of(session));

        TrainingSession result = trainingSessionService.getSessionById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Obtenir une séance par ID inexistant → NoSuchElementException")
    void testGetById_NotFound() {
        when(trainingSessionRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingSessionService.getSessionById(99L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining("99");
    }

    // ── US 3.2 – Modifier une séance ────────────────────────────────────

    @Test
    @DisplayName("US 3.2 – Modifier une séance existante")
    void testUpdateSession_Success() {
        TrainingSession updated = new TrainingSession();
        updated.setTitle("Entraînement Vitesse Mercredi");
        updated.setSessionDate(LocalDate.now().plusDays(3));
        updated.setStartTime(LocalTime.of(9, 0));
        updated.setEndTime(LocalTime.of(11, 0));
        updated.setLocation("Piscine Municipale");
        updated.setGroupName("Juniors");
        updated.setCoachName("Sami Kchaou");
        updated.setMaxCapacity(15);
        updated.setSessionType(SessionType.VITESSE);
        updated.setStatus(SessionStatus.PLANIFIEE);

        when(trainingSessionRepo.findById(1L)).thenReturn(Optional.of(session));
        when(trainingSessionRepo.save(any(TrainingSession.class))).thenReturn(session);

        TrainingSession result = trainingSessionService.updateSession(1L, updated);

        assertThat(result).isNotNull();
        verify(trainingSessionRepo, times(1)).save(any());
    }

    // ── US 3.3 – Supprimer une séance ───────────────────────────────────

    @Test
    @DisplayName("US 3.3 – Supprimer une séance existante")
    void testDeleteSession_Success() {
        when(trainingSessionRepo.findById(1L)).thenReturn(Optional.of(session));
        doNothing().when(trainingSessionRepo).delete(session);

        trainingSessionService.deleteSession(1L);

        verify(trainingSessionRepo, times(1)).delete(session);
    }

    @Test
    @DisplayName("US 3.3 – Supprimer séance inexistante → NoSuchElementException")
    void testDeleteSession_NotFound() {
        when(trainingSessionRepo.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingSessionService.deleteSession(99L))
                .isInstanceOf(NoSuchElementException.class);

        verify(trainingSessionRepo, never()).delete(any());
    }
}
