package com.swimming.sportservice.service;

import com.swimming.sportservice.dto.CompetitionDto;
import com.swimming.sportservice.entity.Competition;
import com.swimming.sportservice.entity.enums.CompetitionStatus;
import com.swimming.sportservice.exception.ResourceNotFoundException;
import com.swimming.sportservice.mapper.EntityMapper;
import com.swimming.sportservice.repository.CompetitionRepository;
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
public class CompetitionService {

    private final CompetitionRepository competitionRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<CompetitionDto.Response> findAll() {
        log.debug("Fetching all competitions");
        return competitionRepository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CompetitionDto.Response findById(Long id) {
        log.debug("Fetching competition with id: {}", id);
        Competition competition = competitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competition", "id", id));
        return mapper.toDto(competition);
    }

    @Transactional(readOnly = true)
    public List<CompetitionDto.Response> findByStatus(CompetitionStatus status) {
        return competitionRepository.findByStatus(status).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public CompetitionDto.Response create(CompetitionDto.Request request) {
        log.info("Creating competition: {}", request.getName());

        Competition competition = mapper.toEntity(request);
        if (competition.getStatus() == null) {
            competition.setStatus(CompetitionStatus.UPCOMING);
        }

        Competition saved = competitionRepository.save(competition);
        log.info("Competition created with id: {}", saved.getId());
        return mapper.toDto(saved);
    }

    public CompetitionDto.Response update(Long id, CompetitionDto.Request request) {
        log.info("Updating competition with id: {}", id);

        Competition competition = competitionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competition", "id", id));

        competition.setName(request.getName());
        competition.setCompetitionDate(request.getCompetitionDate());
        competition.setLocation(request.getLocation());
        competition.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            competition.setStatus(request.getStatus());
        }

        Competition updated = competitionRepository.save(competition);
        return mapper.toDto(updated);
    }

    public void delete(Long id) {
        log.info("Deleting competition with id: {}", id);
        if (!competitionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Competition", "id", id);
        }
        competitionRepository.deleteById(id);
    }
}
