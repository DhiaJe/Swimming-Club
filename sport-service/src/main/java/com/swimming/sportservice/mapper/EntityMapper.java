package com.swimming.sportservice.mapper;

import com.swimming.sportservice.dto.*;
import com.swimming.sportservice.entity.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Maps between JPA entities and DTOs for all domain objects.
 */
@Component
public class EntityMapper {

    // ─── SWIMMER ────────────────────────────────────────

    public Swimmer toEntity(SwimmerDto.Request dto) {
        return Swimmer.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .dateOfBirth(dto.getDateOfBirth())
                .gender(dto.getGender())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .level(dto.getLevel())
                .keycloakId(dto.getKeycloakId())
                .build();
    }

    public SwimmerDto.Response toDto(Swimmer entity) {
        return SwimmerDto.Response.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .dateOfBirth(entity.getDateOfBirth())
                .gender(entity.getGender())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .level(entity.getLevel())
                .coachId(entity.getCoach() != null ? entity.getCoach().getId() : null)
                .coachName(entity.getCoach() != null
                        ? entity.getCoach().getFirstName() + " " + entity.getCoach().getLastName()
                        : null)
                .keycloakId(entity.getKeycloakId())
                .build();
    }

    // ─── COACH ──────────────────────────────────────────

    public Coach toEntity(CoachDto.Request dto) {
        return Coach.builder()
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .email(dto.getEmail())
                .phone(dto.getPhone())
                .specialization(dto.getSpecialization())
                .keycloakId(dto.getKeycloakId())
                .build();
    }

    public CoachDto.Response toDto(Coach entity) {
        return CoachDto.Response.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .specialization(entity.getSpecialization())
                .keycloakId(entity.getKeycloakId())
                .swimmerCount(entity.getSwimmers() != null ? entity.getSwimmers().size() : 0)
                .build();
    }

    // ─── TRAINING SESSION ───────────────────────────────

    public TrainingSession toEntity(TrainingSessionDto.Request dto) {
        return TrainingSession.builder()
                .sessionDate(dto.getSessionDate())
                .startTime(dto.getStartTime())
                .durationMinutes(dto.getDurationMinutes())
                .location(dto.getLocation())
                .objective(dto.getObjective())
                .build();
    }

    public TrainingSessionDto.Response toDto(TrainingSession entity) {
        List<TrainingSessionDto.SwimmerSummary> swimmerSummaries =
                entity.getSwimmers() != null
                        ? entity.getSwimmers().stream()
                            .map(s -> TrainingSessionDto.SwimmerSummary.builder()
                                    .id(s.getId())
                                    .firstName(s.getFirstName())
                                    .lastName(s.getLastName())
                                    .build())
                            .collect(Collectors.toList())
                        : Collections.emptyList();

        return TrainingSessionDto.Response.builder()
                .id(entity.getId())
                .sessionDate(entity.getSessionDate())
                .startTime(entity.getStartTime())
                .durationMinutes(entity.getDurationMinutes())
                .location(entity.getLocation())
                .objective(entity.getObjective())
                .coachId(entity.getCoach().getId())
                .coachName(entity.getCoach().getFirstName() + " " + entity.getCoach().getLastName())
                .swimmers(swimmerSummaries)
                .build();
    }

    // ─── COMPETITION ────────────────────────────────────

    public Competition toEntity(CompetitionDto.Request dto) {
        return Competition.builder()
                .name(dto.getName())
                .competitionDate(dto.getCompetitionDate())
                .location(dto.getLocation())
                .status(dto.getStatus())
                .description(dto.getDescription())
                .build();
    }

    public CompetitionDto.Response toDto(Competition entity) {
        List<EventDto.Response> eventResponses =
                entity.getEvents() != null
                        ? entity.getEvents().stream()
                            .map(this::toDto)
                            .collect(Collectors.toList())
                        : Collections.emptyList();

        return CompetitionDto.Response.builder()
                .id(entity.getId())
                .name(entity.getName())
                .competitionDate(entity.getCompetitionDate())
                .location(entity.getLocation())
                .status(entity.getStatus())
                .description(entity.getDescription())
                .eventCount(eventResponses.size())
                .events(eventResponses)
                .build();
    }

    // ─── EVENT ──────────────────────────────────────────

    public Event toEntity(EventDto.Request dto) {
        return Event.builder()
                .distance(dto.getDistance())
                .style(dto.getStyle())
                .ageCategory(dto.getAgeCategory())
                .build();
    }

    public EventDto.Response toDto(Event entity) {
        return EventDto.Response.builder()
                .id(entity.getId())
                .distance(entity.getDistance())
                .style(entity.getStyle())
                .ageCategory(entity.getAgeCategory())
                .competitionId(entity.getCompetition().getId())
                .competitionName(entity.getCompetition().getName())
                .registrationCount(entity.getRegistrations() != null
                        ? entity.getRegistrations().size() : 0)
                .build();
    }

    // ─── REGISTRATION ───────────────────────────────────

    public RegistrationDto.Response toDto(Registration entity) {
        return RegistrationDto.Response.builder()
                .id(entity.getId())
                .swimmerId(entity.getSwimmer().getId())
                .swimmerName(entity.getSwimmer().getFirstName() + " " + entity.getSwimmer().getLastName())
                .eventId(entity.getEvent().getId())
                .eventDescription(entity.getEvent().getDistance() + "m " + entity.getEvent().getStyle())
                .registrationDate(entity.getRegistrationDate())
                .hasResult(entity.getResult() != null)
                .build();
    }

    // ─── RESULT ─────────────────────────────────────────

    public ResultDto.Response toDto(Result entity) {
        Registration reg = entity.getRegistration();
        return ResultDto.Response.builder()
                .id(entity.getId())
                .registrationId(reg.getId())
                .swimmerId(reg.getSwimmer().getId())
                .swimmerName(reg.getSwimmer().getFirstName() + " " + reg.getSwimmer().getLastName())
                .eventId(reg.getEvent().getId())
                .eventDescription(reg.getEvent().getDistance() + "m " + reg.getEvent().getStyle())
                .timeInMillis(entity.getTimeInMillis())
                .formattedTime(formatTime(entity.getTimeInMillis()))
                .rank(entity.getRank())
                .points(entity.getPoints())
                .build();
    }

    /**
     * Formats milliseconds into mm:ss.SSS format (e.g. 01:23.456)
     */
    private String formatTime(long millis) {
        long minutes = millis / 60000;
        long seconds = (millis % 60000) / 1000;
        long ms = millis % 1000;
        return String.format("%02d:%02d.%03d", minutes, seconds, ms);
    }
}
