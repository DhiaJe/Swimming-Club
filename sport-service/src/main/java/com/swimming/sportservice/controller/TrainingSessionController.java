package com.swimming.sportservice.controller;

import com.swimming.sportservice.dto.TrainingSessionDto;
import com.swimming.sportservice.service.TrainingSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sport/training-sessions")
@RequiredArgsConstructor
public class TrainingSessionController {

    private final TrainingSessionService sessionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<List<TrainingSessionDto.Response>> getAll() {
        return ResponseEntity.ok(sessionService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<TrainingSessionDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(sessionService.findById(id));
    }

    @GetMapping("/coach/{coachId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<List<TrainingSessionDto.Response>> getByCoach(@PathVariable Long coachId) {
        return ResponseEntity.ok(sessionService.findByCoachId(coachId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<TrainingSessionDto.Response> create(
            @Valid @RequestBody TrainingSessionDto.Request request) {
        return new ResponseEntity<>(sessionService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<TrainingSessionDto.Response> update(
            @PathVariable Long id, @Valid @RequestBody TrainingSessionDto.Request request) {
        return ResponseEntity.ok(sessionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        sessionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
