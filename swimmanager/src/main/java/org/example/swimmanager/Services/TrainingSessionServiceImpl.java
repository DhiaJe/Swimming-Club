package org.example.swimmanager.Services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.swimmanager.Entities.SessionStatus;
import org.example.swimmanager.Entities.SessionType;
import org.example.swimmanager.Entities.TrainingSession;
import org.example.swimmanager.Repositories.TrainingSessionRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Implementation of ITrainingSessionService.
 * Follows the same pattern as ChambreServiceImpl in the reference project.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TrainingSessionServiceImpl implements ITrainingSessionService {

    private final TrainingSessionRepo trainingSessionRepo;

    // ── CREATE ──────────────────────────────────────────────────────────────

    @Override
    public TrainingSession createSession(TrainingSession session) {
        log.info("Creating new training session: {}", session.getTitle());
        validateSessionTimes(session);
        return trainingSessionRepo.save(session);
    }

    // ── READ ────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> getAllSessions() {
        log.info("Fetching all training sessions");
        return trainingSessionRepo.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingSession getSessionById(Long id) {
        log.info("Fetching training session with id: {}", id);
        return trainingSessionRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException(
                        "Séance introuvable avec l'ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> getSessionsByCoach(String coachName) {
        log.info("Fetching sessions for coach: {}", coachName);
        return trainingSessionRepo.findByCoachNameContainingIgnoreCase(coachName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> getSessionsByGroup(String groupName) {
        log.info("Fetching sessions for group: {}", groupName);
        return trainingSessionRepo.findByGroupNameContainingIgnoreCase(groupName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> getSessionsBySwimmerId(Long swimmerId) {
        log.info("Fetching sessions for swimmer ID: {}", swimmerId);
        return trainingSessionRepo.findBySwimmerId(swimmerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> getSessionsBySwimmerName(String swimmerName) {
        log.info("Fetching sessions for swimmer name: {}", swimmerName);
        return trainingSessionRepo.findBySwimmerNameContainingIgnoreCase(swimmerName);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> getSessionsByDate(LocalDate date) {
        log.info("Fetching sessions on date: {}", date);
        return trainingSessionRepo.findBySessionDate(date);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> getSessionsByDateRange(LocalDate start, LocalDate end) {
        log.info("Fetching sessions between {} and {}", start, end);
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("La date de début doit être avant la date de fin");
        }
        return trainingSessionRepo.findBySessionDateBetween(start, end);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> getSessionsByStatus(SessionStatus status) {
        log.info("Fetching sessions with status: {}", status);
        return trainingSessionRepo.findByStatus(status);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> getSessionsByType(SessionType sessionType) {
        log.info("Fetching sessions of type: {}", sessionType);
        return trainingSessionRepo.findBySessionType(sessionType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainingSession> searchSessions(String keyword) {
        log.info("Searching sessions with keyword: {}", keyword);
        return trainingSessionRepo.searchByKeyword(keyword);
    }

    // ── UPDATE ──────────────────────────────────────────────────────────────

    @Override
    public TrainingSession updateSession(Long id, TrainingSession updatedSession) {
        log.info("Updating training session with id: {}", id);
        TrainingSession existing = getSessionById(id);
        validateSessionTimes(updatedSession);

        existing.setTitle(updatedSession.getTitle());
        existing.setSessionDate(updatedSession.getSessionDate());
        existing.setStartTime(updatedSession.getStartTime());
        existing.setEndTime(updatedSession.getEndTime());
        existing.setLocation(updatedSession.getLocation());
        existing.setGroupName(updatedSession.getGroupName());
        existing.setSwimmerId(updatedSession.getSwimmerId());
        existing.setSwimmerName(updatedSession.getSwimmerName());
        existing.setCoachName(updatedSession.getCoachName());
        existing.setMaxCapacity(updatedSession.getMaxCapacity());
        existing.setNotes(updatedSession.getNotes());
        existing.setSessionType(updatedSession.getSessionType());
        existing.setStatus(updatedSession.getStatus());

        return trainingSessionRepo.save(existing);
    }

    // ── DELETE ──────────────────────────────────────────────────────────────

    @Override
    public void deleteSession(Long id) {
        log.info("Deleting training session with id: {}", id);
        TrainingSession session = getSessionById(id);
        trainingSessionRepo.delete(session);
        log.info("Training session deleted successfully: {}", id);
    }

    // ── PRIVATE HELPERS ─────────────────────────────────────────────────────

    private void validateSessionTimes(TrainingSession session) {
        if (session.getStartTime() != null && session.getEndTime() != null) {
            if (!session.getStartTime().isBefore(session.getEndTime())) {
                throw new IllegalArgumentException(
                        "L'heure de début doit être avant l'heure de fin");
            }
        }
        
        // Validation: Must have either a group OR a swimmer
        boolean hasGroup = session.getGroupName() != null && !session.getGroupName().isBlank();
        boolean hasSwimmer = session.getSwimmerId() != null || (session.getSwimmerName() != null && !session.getSwimmerName().isBlank());
        
        if (!hasGroup && !hasSwimmer) {
            throw new IllegalArgumentException("La séance doit être assignée à un groupe ou à un nageur individuel");
        }
    }
}
