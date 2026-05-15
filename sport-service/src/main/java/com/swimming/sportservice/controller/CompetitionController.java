package com.swimming.sportservice.controller;

import com.swimming.sportservice.dto.CompetitionDto;
import com.swimming.sportservice.entity.enums.CompetitionStatus;
import com.swimming.sportservice.service.CompetitionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sport/competitions")
@RequiredArgsConstructor
public class CompetitionController {

    private final CompetitionService competitionService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<CompetitionDto.Response>> getAll(
            @RequestParam(required = false) CompetitionStatus status) {
        if (status != null) {
            return ResponseEntity.ok(competitionService.findByStatus(status));
        }
        return ResponseEntity.ok(competitionService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<CompetitionDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(competitionService.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CompetitionDto.Response> create(
            @Valid @RequestBody CompetitionDto.Request request) {
        return new ResponseEntity<>(competitionService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CompetitionDto.Response> update(
            @PathVariable Long id, @Valid @RequestBody CompetitionDto.Request request) {
        return ResponseEntity.ok(competitionService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        competitionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
