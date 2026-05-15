package org.example.swimmanager.Repositories;

import org.example.swimmanager.Entities.SessionStatus;
import org.example.swimmanager.Entities.SessionType;
import org.example.swimmanager.Entities.TrainingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;


@Repository
public interface TrainingSessionRepo extends JpaRepository<TrainingSession, Long> {

    // Find sessions by coach name
    List<TrainingSession> findByCoachNameContainingIgnoreCase(String coachName);

    // Find sessions by group name
    List<TrainingSession> findByGroupNameContainingIgnoreCase(String groupName);

    // Find sessions by date
    List<TrainingSession> findBySessionDate(LocalDate date);

    // Find sessions by date range
    List<TrainingSession> findBySessionDateBetween(LocalDate start, LocalDate end);

    // Find sessions by individual swimmer ID
    List<TrainingSession> findBySwimmerId(Long swimmerId);

    // Find sessions by swimmer name (partial match, case‑insensitive)
    List<TrainingSession> findBySwimmerNameContainingIgnoreCase(String swimmerName);

    // Find sessions by status
    List<TrainingSession> findByStatus(SessionStatus status);

    // Find sessions by type
    List<TrainingSession> findBySessionType(SessionType sessionType);

    // Search by coach OR group (used by US 3.7)
    @Query("SELECT ts FROM TrainingSession ts WHERE " +
           "LOWER(ts.coachName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ts.groupName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(ts.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<TrainingSession> searchByKeyword(@Param("keyword") String keyword);
}
