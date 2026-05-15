package com.swimming.sportservice.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

public class RegistrationDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotNull(message = "Swimmer ID is required")
        private Long swimmerId;

        @NotNull(message = "Event ID is required")
        private Long eventId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private Long swimmerId;
        private String swimmerName;
        private Long eventId;
        private String eventDescription;
        private LocalDateTime registrationDate;
        private boolean hasResult;
    }
}
