package com.swimming.sportservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class ResultDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotNull(message = "Registration ID is required")
        private Long registrationId;

        @NotNull(message = "Time in milliseconds is required")
        @Min(value = 1, message = "Time must be positive")
        private Long timeInMillis;

        private Integer rank;

        private Double points;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private Long registrationId;
        private Long swimmerId;
        private String swimmerName;
        private Long eventId;
        private String eventDescription;
        private Long timeInMillis;
        private String formattedTime;
        private Integer rank;
        private Double points;
    }
}
