package com.swimming.sportservice.dto;

import jakarta.validation.constraints.*;
import lombok.*;

public class CoachDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank(message = "First name is required")
        @Size(max = 100)
        private String firstName;

        @NotBlank(message = "Last name is required")
        @Size(max = 100)
        private String lastName;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @Size(max = 20)
        private String phone;

        @Size(max = 100)
        private String specialization;

        private String keycloakId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String firstName;
        private String lastName;
        private String email;
        private String phone;
        private String specialization;
        private String keycloakId;
        private int swimmerCount;
    }
}
