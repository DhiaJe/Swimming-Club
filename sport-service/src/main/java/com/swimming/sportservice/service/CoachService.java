package com.swimming.sportservice.service;

import com.swimming.sportservice.dto.CoachDto;
import com.swimming.sportservice.entity.Coach;
import com.swimming.sportservice.exception.DuplicateResourceException;
import com.swimming.sportservice.exception.ResourceNotFoundException;
import com.swimming.sportservice.mapper.EntityMapper;
import com.swimming.sportservice.repository.CoachRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CoachService {

    private final CoachRepository coachRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<CoachDto.Response> findAll() {
        log.debug("Fetching all coaches");
        return coachRepository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CoachDto.Response findById(Long id) {
        log.debug("Fetching coach with id: {}", id);
        Coach coach = coachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coach", "id", id));
        return mapper.toDto(coach);
    }

    @Transactional(readOnly = true)
    public CoachDto.Response findByKeycloakId(String keycloakId) {
        Coach coach = coachRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new ResourceNotFoundException("Coach", "keycloakId", keycloakId));
        return mapper.toDto(coach);
    }

    public CoachDto.Response create(CoachDto.Request request) {
        log.info("Creating coach: {} {}", request.getFirstName(), request.getLastName());

        if (coachRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Coach", "email", request.getEmail());
        }

        Coach coach = mapper.toEntity(request);
        Coach saved = coachRepository.save(coach);
        log.info("Coach created with id: {}", saved.getId());
        return mapper.toDto(saved);
    }

    public CoachDto.Response update(Long id, CoachDto.Request request) {
        log.info("Updating coach with id: {}", id);

        Coach coach = coachRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coach", "id", id));

        // Check email uniqueness (only if changed)
        if (!coach.getEmail().equals(request.getEmail()) &&
                coachRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Coach", "email", request.getEmail());
        }

        coach.setFirstName(request.getFirstName());
        coach.setLastName(request.getLastName());
        coach.setEmail(request.getEmail());
        coach.setPhone(request.getPhone());
        coach.setSpecialization(request.getSpecialization());
        if (request.getKeycloakId() != null) {
            coach.setKeycloakId(request.getKeycloakId());
        }

        Coach updated = coachRepository.save(coach);
        return mapper.toDto(updated);
    }

    public void delete(Long id) {
        log.info("Deleting coach with id: {}", id);
        if (!coachRepository.existsById(id)) {
            throw new ResourceNotFoundException("Coach", "id", id);
        }
        coachRepository.deleteById(id);
    }
}
