package com.swimming.sportservice.dto;

import com.swimming.sportservice.entity.enums.CompetitionStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.List;

public class CompetitionDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank(message = "Competition name is required")
        @Size(max = 200)
        private String name;

        @NotNull(message = "Competition date is required")
        private LocalDate competitionDate;

        @NotBlank(message = "Location is required")
        @Size(max = 200)
        private String location;

        private CompetitionStatus status;

        private String description;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String name;
        private LocalDate competitionDate;
        private String location;
        private CompetitionStatus status;
        private String description;
        private int eventCount;
        private List<EventDto.Response> events;
    }
}
