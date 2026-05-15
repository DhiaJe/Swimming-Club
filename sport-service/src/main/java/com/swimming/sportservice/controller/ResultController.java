package com.swimming.sportservice.controller;

import com.swimming.sportservice.dto.ResultDto;
import com.swimming.sportservice.service.ResultService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sport/results")
@RequiredArgsConstructor
public class ResultController {

    private final ResultService resultService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<ResultDto.Response>> getAll() {
        return ResponseEntity.ok(resultService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<ResultDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(resultService.findById(id));
    }

    @GetMapping("/swimmer/{swimmerId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<ResultDto.Response>> getBySwimmer(@PathVariable Long swimmerId) {
        return ResponseEntity.ok(resultService.findBySwimmerId(swimmerId));
    }

    @GetMapping("/event/{eventId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<ResultDto.Response>> getByEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(resultService.findByEventId(eventId));
    }

    @GetMapping("/competition/{competitionId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<ResultDto.Response>> getByCompetition(@PathVariable Long competitionId) {
        return ResponseEntity.ok(resultService.findByCompetitionId(competitionId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<ResultDto.Response> create(@Valid @RequestBody ResultDto.Request request) {
        return new ResponseEntity<>(resultService.create(request), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<ResultDto.Response> update(
            @PathVariable Long id, @Valid @RequestBody ResultDto.Request request) {
        return ResponseEntity.ok(resultService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        resultService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
