package com.swimming.sportservice.controller;

import com.swimming.sportservice.dto.EventDto;
import com.swimming.sportservice.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sport/events")
@RequiredArgsConstructor
public class EventController {

    private final EventService eventService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<EventDto.Response>> getAll() {
        return ResponseEntity.ok(eventService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<EventDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.findById(id));
    }

    @GetMapping("/competition/{competitionId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<EventDto.Response>> getByCompetition(@PathVariable Long competitionId) {
        return ResponseEntity.ok(eventService.findByCompetitionId(competitionId));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventDto.Response> create(@Valid @RequestBody EventDto.Request request) {
        return new ResponseEntity<>(eventService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EventDto.Response> update(
            @PathVariable Long id, @Valid @RequestBody EventDto.Request request) {
        return ResponseEntity.ok(eventService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        eventService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
