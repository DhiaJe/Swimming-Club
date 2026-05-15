package com.swimming.sportservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class TrainingSessionDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotNull(message = "Session date is required")
        private LocalDate sessionDate;

        @NotNull(message = "Start time is required")
        private LocalTime startTime;

        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be at least 1 minute")
        private Integer durationMinutes;

        @NotBlank(message = "Location is required")
        @Size(max = 200)
        private String location;

        private String objective;

        @NotNull(message = "Coach ID is required")
        private Long coachId;

        private List<Long> swimmerIds;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private LocalDate sessionDate;
        private LocalTime startTime;
        private Integer durationMinutes;
        private String location;
        private String objective;
        private Long coachId;
        private String coachName;
        private List<SwimmerSummary> swimmers;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SwimmerSummary {
        private Long id;
        private String firstName;
        private String lastName;
    }
}
