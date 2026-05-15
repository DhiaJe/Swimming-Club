package com.swimming.sportservice.service;

import com.swimming.sportservice.dto.TrainingSessionDto;
import com.swimming.sportservice.entity.Coach;
import com.swimming.sportservice.entity.Swimmer;
import com.swimming.sportservice.entity.TrainingSession;
import com.swimming.sportservice.exception.ResourceNotFoundException;
import com.swimming.sportservice.mapper.EntityMapper;
import com.swimming.sportservice.repository.CoachRepository;
import com.swimming.sportservice.repository.SwimmerRepository;
import com.swimming.sportservice.repository.TrainingSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TrainingSessionService {

    private final TrainingSessionRepository sessionRepository;
    private final CoachRepository coachRepository;
    private final SwimmerRepository swimmerRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<TrainingSessionDto.Response> findAll() {
        log.debug("Fetching all training sessions");
        return sessionRepository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public TrainingSessionDto.Response findById(Long id) {
        log.debug("Fetching training session with id: {}", id);
        TrainingSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TrainingSession", "id", id));
        return mapper.toDto(session);
    }

    @Transactional(readOnly = true)
    public List<TrainingSessionDto.Response> findByCoachId(Long coachId) {
        return sessionRepository.findByCoachId(coachId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<TrainingSessionDto.Response> findBySwimmerId(Long swimmerId) {
        return sessionRepository.findBySwimmersId(swimmerId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public TrainingSessionDto.Response create(TrainingSessionDto.Request request) {
        log.info("Creating training session on {}", request.getSessionDate());

        Coach coach = coachRepository.findById(request.getCoachId())
                .orElseThrow(() -> new ResourceNotFoundException("Coach", "id", request.getCoachId()));

        TrainingSession session = mapper.toEntity(request);
        session.setCoach(coach);

        if (request.getSwimmerIds() != null && !request.getSwimmerIds().isEmpty()) {
            List<Swimmer> swimmers = swimmerRepository.findAllById(request.getSwimmerIds());
            if (swimmers.size() != request.getSwimmerIds().size()) {
                throw new ResourceNotFoundException("One or more swimmers not found");
            }
            session.setSwimmers(new ArrayList<>(swimmers));
        }

        TrainingSession saved = sessionRepository.save(session);
        log.info("Training session created with id: {}", saved.getId());
        return mapper.toDto(saved);
    }

    public TrainingSessionDto.Response update(Long id, TrainingSessionDto.Request request) {
        log.info("Updating training session with id: {}", id);

        TrainingSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TrainingSession", "id", id));

        Coach coach = coachRepository.findById(request.getCoachId())
                .orElseThrow(() -> new ResourceNotFoundException("Coach", "id", request.getCoachId()));

        session.setSessionDate(request.getSessionDate());
        session.setStartTime(request.getStartTime());
        session.setDurationMinutes(request.getDurationMinutes());
        session.setLocation(request.getLocation());
        session.setObjective(request.getObjective());
        session.setCoach(coach);

        if (request.getSwimmerIds() != null) {
            List<Swimmer> swimmers = swimmerRepository.findAllById(request.getSwimmerIds());
            session.getSwimmers().clear();
            session.getSwimmers().addAll(swimmers);
        }

        TrainingSession updated = sessionRepository.save(session);
        return mapper.toDto(updated);
    }

    public void delete(Long id) {
        log.info("Deleting training session with id: {}", id);
        if (!sessionRepository.existsById(id)) {
            throw new ResourceNotFoundException("TrainingSession", "id", id);
        }
        sessionRepository.deleteById(id);
    }
}
