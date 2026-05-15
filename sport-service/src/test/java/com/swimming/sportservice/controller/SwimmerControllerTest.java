package com.swimming.sportservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swimming.sportservice.dto.SwimmerDto;
import com.swimming.sportservice.entity.enums.Gender;
import com.swimming.sportservice.entity.enums.Level;
import com.swimming.sportservice.service.SwimmerService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SwimmerController.class)
class SwimmerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private SwimmerService swimmerService;

    @Test
    @WithMockUser(roles = "ADMIN")
    void getAllSwimmers_asAdmin_shouldReturn200() throws Exception {
        SwimmerDto.Response swimmer = SwimmerDto.Response.builder()
                .id(1L).firstName("Yassine").lastName("Trabelsi")
                .email("yassine@test.com").gender(Gender.MALE).level(Level.ADVANCED)
                .dateOfBirth(LocalDate.of(2000, 5, 15)).build();

        when(swimmerService.findAll()).thenReturn(List.of(swimmer));

        mockMvc.perform(get("/api/sport/swimmers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].firstName").value("Yassine"));
    }

    @Test
    @WithMockUser(roles = "SWIMMER")
    void getAllSwimmers_asSwimmer_shouldReturn403() throws Exception {
        mockMvc.perform(get("/api/sport/swimmers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createSwimmer_valid_shouldReturn201() throws Exception {
        SwimmerDto.Request request = SwimmerDto.Request.builder()
                .firstName("Ali").lastName("Mansouri").email("ali@test.com")
                .dateOfBirth(LocalDate.of(2001, 3, 10)).gender(Gender.MALE)
                .level(Level.BEGINNER).build();

        SwimmerDto.Response response = SwimmerDto.Response.builder()
                .id(2L).firstName("Ali").lastName("Mansouri").email("ali@test.com")
                .dateOfBirth(LocalDate.of(2001, 3, 10)).gender(Gender.MALE)
                .level(Level.BEGINNER).build();

        when(swimmerService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/sport/swimmers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Ali"));
    }

    @Test
    @WithMockUser(roles = "COACH")
    void deleteSwimmer_asCoach_shouldReturn403() throws Exception {
        mockMvc.perform(delete("/api/sport/swimmers/1").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void deleteSwimmer_asAdmin_shouldReturn204() throws Exception {
        mockMvc.perform(delete("/api/sport/swimmers/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}
