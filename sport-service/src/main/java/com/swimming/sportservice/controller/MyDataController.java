package com.swimming.sportservice.controller;

import com.swimming.sportservice.dto.*;
import com.swimming.sportservice.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Self-service controller: allows authenticated users (especially swimmers)
 * to view their own data using their Keycloak identity.
 */
@RestController
@RequestMapping("/api/sport/my")
@RequiredArgsConstructor
public class MyDataController {

    private final SwimmerService swimmerService;
    private final TrainingSessionService sessionService;
    private final RegistrationService registrationService;
    private final ResultService resultService;

    @GetMapping("/profile")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<SwimmerDto.Response> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        return ResponseEntity.ok(swimmerService.findByKeycloakId(keycloakId));
    }

    @GetMapping("/training-sessions")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<TrainingSessionDto.Response>> getMySessions(
            @AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        SwimmerDto.Response swimmer = swimmerService.findByKeycloakId(keycloakId);
        return ResponseEntity.ok(sessionService.findBySwimmerId(swimmer.getId()));
    }

    @GetMapping("/registrations")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<RegistrationDto.Response>> getMyRegistrations(
            @AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        SwimmerDto.Response swimmer = swimmerService.findByKeycloakId(keycloakId);
        return ResponseEntity.ok(registrationService.findBySwimmerId(swimmer.getId()));
    }

    @GetMapping("/results")
    @PreAuthorize("hasAnyRole('ADMIN','COACH','SWIMMER')")
    public ResponseEntity<List<ResultDto.Response>> getMyResults(
            @AuthenticationPrincipal Jwt jwt) {
        String keycloakId = jwt.getSubject();
        SwimmerDto.Response swimmer = swimmerService.findByKeycloakId(keycloakId);
        return ResponseEntity.ok(resultService.findBySwimmerId(swimmer.getId()));
    }
}
