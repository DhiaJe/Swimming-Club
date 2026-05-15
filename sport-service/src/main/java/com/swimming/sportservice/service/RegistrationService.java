package com.swimming.sportservice.service;

import com.swimming.sportservice.dto.RegistrationDto;
import com.swimming.sportservice.entity.Event;
import com.swimming.sportservice.entity.Registration;
import com.swimming.sportservice.entity.Swimmer;
import com.swimming.sportservice.exception.DuplicateResourceException;
import com.swimming.sportservice.exception.ResourceNotFoundException;
import com.swimming.sportservice.mapper.EntityMapper;
import com.swimming.sportservice.repository.EventRepository;
import com.swimming.sportservice.repository.RegistrationRepository;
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
public class RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final SwimmerRepository swimmerRepository;
    private final EventRepository eventRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<RegistrationDto.Response> findAll() {
        return registrationRepository.findAll().stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public RegistrationDto.Response findById(Long id) {
        Registration reg = registrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registration", "id", id));
        return mapper.toDto(reg);
    }

    @Transactional(readOnly = true)
    public List<RegistrationDto.Response> findBySwimmerId(Long swimmerId) {
        return registrationRepository.findBySwimmerId(swimmerId).stream()
                .map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RegistrationDto.Response> findByEventId(Long eventId) {
        return registrationRepository.findByEventId(eventId).stream()
                .map(mapper::toDto).collect(Collectors.toList());
    }

    public RegistrationDto.Response create(RegistrationDto.Request request) {
        log.info("Registering swimmer {} for event {}", request.getSwimmerId(), request.getEventId());
        if (registrationRepository.existsBySwimmerIdAndEventId(request.getSwimmerId(), request.getEventId())) {
            throw new DuplicateResourceException("Swimmer already registered for this event");
        }
        Swimmer swimmer = swimmerRepository.findById(request.getSwimmerId())
                .orElseThrow(() -> new ResourceNotFoundException("Swimmer", "id", request.getSwimmerId()));
        Event event = eventRepository.findById(request.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event", "id", request.getEventId()));
        Registration reg = Registration.builder().swimmer(swimmer).event(event).build();
        Registration saved = registrationRepository.save(reg);
        return mapper.toDto(saved);
    }

    public void delete(Long id) {
        if (!registrationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Registration", "id", id);
        }
        registrationRepository.deleteById(id);
    }
}
