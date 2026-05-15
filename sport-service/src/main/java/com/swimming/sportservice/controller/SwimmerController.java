package com.swimming.sportservice.controller;

import com.swimming.sportservice.dto.SwimmerDto;
import com.swimming.sportservice.service.SwimmerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sport/swimmers")
@RequiredArgsConstructor
public class SwimmerController {

    private final SwimmerService swimmerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<List<SwimmerDto.Response>> getAll() {
        return ResponseEntity.ok(swimmerService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<SwimmerDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(swimmerService.findById(id));
    }

    @GetMapping("/coach/{coachId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<List<SwimmerDto.Response>> getByCoach(@PathVariable Long coachId) {
        return ResponseEntity.ok(swimmerService.findByCoachId(coachId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<SwimmerDto.Response> create(@Valid @RequestBody SwimmerDto.Request request) {
        return new ResponseEntity<>(swimmerService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<SwimmerDto.Response> update(
            @PathVariable Long id, @Valid @RequestBody SwimmerDto.Request request) {
        return ResponseEntity.ok(swimmerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        swimmerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
