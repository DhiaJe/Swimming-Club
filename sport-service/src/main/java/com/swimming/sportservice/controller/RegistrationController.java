package com.swimming.sportservice.controller;

import com.swimming.sportservice.dto.RegistrationDto;
import com.swimming.sportservice.service.RegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sport/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    private final RegistrationService registrationService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<List<RegistrationDto.Response>> getAll() {
        return ResponseEntity.ok(registrationService.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<RegistrationDto.Response> getById(@PathVariable Long id) {
        return ResponseEntity.ok(registrationService.findById(id));
    }

    @GetMapping("/swimmer/{swimmerId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<List<RegistrationDto.Response>> getBySwimmer(@PathVariable Long swimmerId) {
        return ResponseEntity.ok(registrationService.findBySwimmerId(swimmerId));
    }

    @GetMapping("/event/{eventId}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<List<RegistrationDto.Response>> getByEvent(@PathVariable Long eventId) {
        return ResponseEntity.ok(registrationService.findByEventId(eventId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<RegistrationDto.Response> create(
            @Valid @RequestBody RegistrationDto.Request request) {
        return new ResponseEntity<>(registrationService.create(request), HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COACH')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        registrationService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
