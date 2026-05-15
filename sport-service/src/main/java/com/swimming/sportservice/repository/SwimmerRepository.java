package com.swimming.sportservice.repository;

import com.swimming.sportservice.entity.Swimmer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SwimmerRepository extends JpaRepository<Swimmer, Long> {

    Optional<Swimmer> findByEmail(String email);

    Optional<Swimmer> findByKeycloakId(String keycloakId);

    boolean existsByEmail(String email);

    List<Swimmer> findByCoachId(Long coachId);

    @Query("SELECT s FROM Swimmer s JOIN s.registrations r JOIN r.event e WHERE e.competition.id = :competitionId")
    List<Swimmer> findByCompetitionId(@Param("competitionId") Long competitionId);
}
