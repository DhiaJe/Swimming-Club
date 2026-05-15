package com.swimming.sportservice.dto;

import com.swimming.sportservice.entity.enums.SwimmingStyle;
import jakarta.validation.constraints.*;
import lombok.*;

public class EventDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotNull(message = "Distance is required")
        @Min(value = 1, message = "Distance must be positive")
        private Integer distance;

        @NotNull(message = "Swimming style is required")
        private SwimmingStyle style;

        @NotBlank(message = "Age category is required")
        @Size(max = 50)
        private String ageCategory;

        @NotNull(message = "Competition ID is required")
        private Long competitionId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private Integer distance;
        private SwimmingStyle style;
        private String ageCategory;
        private Long competitionId;
        private String competitionName;
        private int registrationCount;
    }
}
