package com.swimclub.repository;

import com.swimclub.entity.Coach;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CoachRepository extends JpaRepository<Coach, Long> {
    Optional<Coach> findByUserId(Long userId);
    List<Coach> findByIsActiveTrue();
    List<Coach> findBySpecialization(String specialization);
}
