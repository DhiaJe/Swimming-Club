package com.swimming.sportservice.repository;

import com.swimming.sportservice.entity.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResultRepository extends JpaRepository<Result, Long> {

    Optional<Result> findByRegistrationId(Long registrationId);

    @Query("SELECT r FROM Result r JOIN r.registration reg WHERE reg.swimmer.id = :swimmerId")
    List<Result> findBySwimmerId(@Param("swimmerId") Long swimmerId);

    @Query("SELECT r FROM Result r JOIN r.registration reg WHERE reg.event.id = :eventId ORDER BY r.timeInMillis ASC")
    List<Result> findByEventIdOrderByTime(@Param("eventId") Long eventId);

    @Query("SELECT r FROM Result r JOIN r.registration reg JOIN reg.event e WHERE e.competition.id = :competitionId ORDER BY r.timeInMillis ASC")
    List<Result> findByCompetitionId(@Param("competitionId") Long competitionId);
}
