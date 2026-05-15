package com.swimclub.repository;

import com.swimclub.entity.Competition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CompetitionRepository extends JpaRepository<Competition, Long> {
    List<Competition> findByStatus(String status);
    List<Competition> findByStartDateBetween(LocalDateTime start, LocalDateTime end);
    List<Competition> findByLevel(String level);
}
