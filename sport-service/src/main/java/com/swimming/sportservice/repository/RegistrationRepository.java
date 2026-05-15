package com.swimming.sportservice.repository;

import com.swimming.sportservice.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    List<Registration> findBySwimmerId(Long swimmerId);

    List<Registration> findByEventId(Long eventId);

    Optional<Registration> findBySwimmerIdAndEventId(Long swimmerId, Long eventId);

    boolean existsBySwimmerIdAndEventId(Long swimmerId, Long eventId);
}
