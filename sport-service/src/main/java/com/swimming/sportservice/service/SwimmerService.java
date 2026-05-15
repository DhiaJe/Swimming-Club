package com.swimming.sportservice.service;

import com.swimming.sportservice.dto.SwimmerDto;
import com.swimming.sportservice.entity.Coach;
import com.swimming.sportservice.entity.Swimmer;
import com.swimming.sportservice.entity.enums.Level;
import com.swimming.sportservice.exception.DuplicateResourceException;
import com.swimming.sportservice.exception.ResourceNotFoundException;
import com.swimming.sportservice.mapper.EntityMapper;
import com.swimming.sportservice.repository.CoachRepository;
import com.swimming.sportservice.repository.SwimmerRepository;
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
public class SwimmerService {

    private final SwimmerRepository swimmerRepository;
    private final CoachRepository coachRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<SwimmerDto.Response> findAll() {
        log.debug("Fetching all swimmers");
        return swimmerRepository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SwimmerDto.Response findById(Long id) {
        log.debug("Fetching swimmer with id: {}", id);
        Swimmer swimmer = swimmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Swimmer", "id", id));
        return mapper.toDto(swimmer);
    }

    @Transactional(readOnly = true)
    public List<SwimmerDto.Response> findByCoachId(Long coachId) {
        log.debug("Fetching swimmers for coach: {}", coachId);
        return swimmerRepository.findByCoachId(coachId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SwimmerDto.Response findByKeycloakId(String keycloakId) {
        Swimmer swimmer = swimmerRepository.findByKeycloakId(keycloakId)
                .orElseThrow(() -> new ResourceNotFoundException("Swimmer", "keycloakId", keycloakId));
        return mapper.toDto(swimmer);
    }

    public SwimmerDto.Response create(SwimmerDto.Request request) {
        log.info("Creating swimmer: {} {}", request.getFirstName(), request.getLastName());

        if (swimmerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Swimmer", "email", request.getEmail());
        }

        Swimmer swimmer = mapper.toEntity(request);

        if (request.getLevel() == null) {
            swimmer.setLevel(Level.BEGINNER);
        }

        if (request.getCoachId() != null) {
            Coach coach = coachRepository.findById(request.getCoachId())
                    .orElseThrow(() -> new ResourceNotFoundException("Coach", "id", request.getCoachId()));
            swimmer.setCoach(coach);
        }

        Swimmer saved = swimmerRepository.save(swimmer);
        log.info("Swimmer created with id: {}", saved.getId());
        return mapper.toDto(saved);
    }

    public SwimmerDto.Response update(Long id, SwimmerDto.Request request) {
        log.info("Updating swimmer with id: {}", id);

        Swimmer swimmer = swimmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Swimmer", "id", id));

        if (!swimmer.getEmail().equals(request.getEmail()) &&
                swimmerRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Swimmer", "email", request.getEmail());
        }

        swimmer.setFirstName(request.getFirstName());
        swimmer.setLastName(request.getLastName());
        swimmer.setDateOfBirth(request.getDateOfBirth());
        swimmer.setGender(request.getGender());
        swimmer.setEmail(request.getEmail());
        swimmer.setPhone(request.getPhone());

        if (request.getLevel() != null) {
            swimmer.setLevel(request.getLevel());
        }

        if (request.getKeycloakId() != null) {
            swimmer.setKeycloakId(request.getKeycloakId());
        }

        if (request.getCoachId() != null) {
            Coach coach = coachRepository.findById(request.getCoachId())
                    .orElseThrow(() -> new ResourceNotFoundException("Coach", "id", request.getCoachId()));
            swimmer.setCoach(coach);
        } else {
            swimmer.setCoach(null);
        }

        Swimmer updated = swimmerRepository.save(swimmer);
        return mapper.toDto(updated);
    }

    public void delete(Long id) {
        log.info("Deleting swimmer with id: {}", id);
        if (!swimmerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Swimmer", "id", id);
        }
        swimmerRepository.deleteById(id);
    }
}
