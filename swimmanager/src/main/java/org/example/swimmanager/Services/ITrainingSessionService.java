package org.example.swimmanager.Services;

import org.example.swimmanager.Entities.SessionStatus;
import org.example.swimmanager.Entities.SessionType;
import org.example.swimmanager.Entities.TrainingSession;

import java.time.LocalDate;
import java.util.List;


public interface ITrainingSessionService {

    // ── CREATE ──────────────────────────────────────────────────────────────
    TrainingSession createSession(TrainingSession session);

    // ── READ ────────────────────────────────────────────────────────────────
    List<TrainingSession> getAllSessions();

    TrainingSession getSessionById(Long id);

    List<TrainingSession> getSessionsByCoach(String coachName);

    List<TrainingSession> getSessionsByGroup(String groupName);

    List<TrainingSession> getSessionsBySwimmerId(Long swimmerId);

    List<TrainingSession> getSessionsBySwimmerName(String swimmerName);

    List<TrainingSession> getSessionsByDate(LocalDate date);

    List<TrainingSession> getSessionsByDateRange(LocalDate start, LocalDate end);

    List<TrainingSession> getSessionsByStatus(SessionStatus status);

    List<TrainingSession> getSessionsByType(SessionType sessionType);

    List<TrainingSession> searchSessions(String keyword);

    // ── UPDATE ──────────────────────────────────────────────────────────────
    TrainingSession updateSession(Long id, TrainingSession updatedSession);

    // ── DELETE ──────────────────────────────────────────────────────────────
    void deleteSession(Long id);
}
