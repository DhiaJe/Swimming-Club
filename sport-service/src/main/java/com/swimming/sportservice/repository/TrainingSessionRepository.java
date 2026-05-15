package com.swimming.sportservice.repository;

import com.swimming.sportservice.entity.TrainingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TrainingSessionRepository extends JpaRepository<TrainingSession, Long> {

    List<TrainingSession> findByCoachId(Long coachId);

    List<TrainingSession> findBySessionDateBetween(LocalDate start, LocalDate end);

    List<TrainingSession> findBySwimmersId(Long swimmerId);
}
