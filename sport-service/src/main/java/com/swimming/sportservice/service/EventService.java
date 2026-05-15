package com.swimming.sportservice.service;

import com.swimming.sportservice.dto.EventDto;
import com.swimming.sportservice.entity.Competition;
import com.swimming.sportservice.entity.Event;
import com.swimming.sportservice.exception.ResourceNotFoundException;
import com.swimming.sportservice.mapper.EntityMapper;
import com.swimming.sportservice.repository.CompetitionRepository;
import com.swimming.sportservice.repository.EventRepository;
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
public class EventService {

    private final EventRepository eventRepository;
    private final CompetitionRepository competitionRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<EventDto.Response> findAll() {
        return eventRepository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EventDto.Response findById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", id));
        return mapper.toDto(event);
    }

    @Transactional(readOnly = true)
    public List<EventDto.Response> findByCompetitionId(Long competitionId) {
        return eventRepository.findByCompetitionId(competitionId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    public EventDto.Response create(EventDto.Request request) {
        log.info("Creating event: {}m {} for competition {}",
                request.getDistance(), request.getStyle(), request.getCompetitionId());

        Competition competition = competitionRepository.findById(request.getCompetitionId())
                .orElseThrow(() -> new ResourceNotFoundException("Competition", "id", request.getCompetitionId()));

        Event event = mapper.toEntity(request);
        event.setCompetition(competition);

        Event saved = eventRepository.save(event);
        log.info("Event created with id: {}", saved.getId());
        return mapper.toDto(saved);
    }

    public EventDto.Response update(Long id, EventDto.Request request) {
        log.info("Updating event with id: {}", id);

        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", id));

        Competition competition = competitionRepository.findById(request.getCompetitionId())
                .orElseThrow(() -> new ResourceNotFoundException("Competition", "id", request.getCompetitionId()));

        event.setDistance(request.getDistance());
        event.setStyle(request.getStyle());
        event.setAgeCategory(request.getAgeCategory());
        event.setCompetition(competition);

        Event updated = eventRepository.save(event);
        return mapper.toDto(updated);
    }

    public void delete(Long id) {
        log.info("Deleting event with id: {}", id);
        if (!eventRepository.existsById(id)) {
            throw new ResourceNotFoundException("Event", "id", id);
        }
        eventRepository.deleteById(id);
    }
}
