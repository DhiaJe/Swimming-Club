package com.swimming.sportservice.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthConverter jwtAuthConverter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )
            .authorizeHttpRequests(auth -> auth
                // Public endpoints
                .requestMatchers("/actuator/**", "/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                // Swimmer endpoints
                .requestMatchers(HttpMethod.GET, "/api/sport/swimmers/**")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.POST, "/api/sport/swimmers")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.PUT, "/api/sport/swimmers/**")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.DELETE, "/api/sport/swimmers/**")
                    .hasRole("ADMIN")

                // Coach endpoints
                .requestMatchers(HttpMethod.GET, "/api/sport/coaches/**")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.POST, "/api/sport/coaches")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/sport/coaches/**")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.DELETE, "/api/sport/coaches/**")
                    .hasRole("ADMIN")

                // Training session endpoints
                .requestMatchers(HttpMethod.GET, "/api/sport/training-sessions/**")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.POST, "/api/sport/training-sessions")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.PUT, "/api/sport/training-sessions/**")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.DELETE, "/api/sport/training-sessions/**")
                    .hasAnyRole("ADMIN", "COACH")

                // Competition endpoints
                .requestMatchers(HttpMethod.GET, "/api/sport/competitions/**")
                    .hasAnyRole("ADMIN", "COACH", "SWIMMER")
                .requestMatchers(HttpMethod.POST, "/api/sport/competitions")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/sport/competitions/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/sport/competitions/**")
                    .hasRole("ADMIN")

                // Event endpoints
                .requestMatchers(HttpMethod.GET, "/api/sport/events/**")
                    .hasAnyRole("ADMIN", "COACH", "SWIMMER")
                .requestMatchers(HttpMethod.POST, "/api/sport/events")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/sport/events/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/sport/events/**")
                    .hasRole("ADMIN")

                // Registration endpoints
                .requestMatchers("/api/sport/registrations/**")
                    .hasAnyRole("ADMIN", "COACH")

                // Result endpoints
                .requestMatchers(HttpMethod.GET, "/api/sport/results/**")
                    .hasAnyRole("ADMIN", "COACH", "SWIMMER")
                .requestMatchers(HttpMethod.POST, "/api/sport/results")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.PUT, "/api/sport/results/**")
                    .hasAnyRole("ADMIN", "COACH")
                .requestMatchers(HttpMethod.DELETE, "/api/sport/results/**")
                    .hasRole("ADMIN")

                // My-data endpoint for swimmers
                .requestMatchers("/api/sport/my/**")
                    .hasAnyRole("ADMIN", "COACH", "SWIMMER")

                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt ->
                    jwt.jwtAuthenticationConverter(jwtAuthConverter)
                )
            );

        return http.build();
    }
}
