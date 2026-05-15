package com.swimming.sportservice.repository;

import com.swimming.sportservice.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findByCompetitionId(Long competitionId);
}
