package com.swimming.sportservice.dto;

import com.swimming.sportservice.entity.enums.Gender;
import com.swimming.sportservice.entity.enums.Level;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;

public class SwimmerDto {

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Request {
        @NotBlank(message = "First name is required")
        @Size(max = 100)
        private String firstName;

        @NotBlank(message = "Last name is required")
        @Size(max = 100)
        private String lastName;

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        private LocalDate dateOfBirth;

        @NotNull(message = "Gender is required")
        private Gender gender;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @Size(max = 20)
        private String phone;

        private Level level;

        private Long coachId;

        private String keycloakId;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Response {
        private Long id;
        private String firstName;
        private String lastName;
        private LocalDate dateOfBirth;
        private Gender gender;
        private String email;
        private String phone;
        private Level level;
        private Long coachId;
        private String coachName;
        private String keycloakId;
    }
}
