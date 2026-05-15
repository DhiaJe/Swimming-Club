package com.swimming.sportservice.controller;

import com.swimming.sportservice.dto.CoachDto;
import com.swimming.sportservice.service.CoachService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sport/coaches")
@RequiredArgsConstructor
public class CoachController {

    private final CoachService coachService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<List<CoachDto.Response>> getAll() {
        return ResponseEntity.ok(coachService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<CoachDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(coachService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CoachDto.Response> create(@Valid @RequestBody CoachDto.Request request) {
        return new ResponseEntity<>(coachService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<CoachDto.Response> update(
            @PathVariable Long id, @Valid @RequestBody CoachDto.Request request) {
        return ResponseEntity.ok(coachService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        coachService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
