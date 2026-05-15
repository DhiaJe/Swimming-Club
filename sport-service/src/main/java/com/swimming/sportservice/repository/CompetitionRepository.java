package com.swimming.sportservice.repository;

import com.swimming.sportservice.entity.Competition;
import com.swimming.sportservice.entity.enums.CompetitionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CompetitionRepository extends JpaRepository<Competition, Long> {

    List<Competition> findByStatus(CompetitionStatus status);

    List<Competition> findByLocationContainingIgnoreCase(String location);
}
