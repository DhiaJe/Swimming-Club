package com.swimming.sportservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swimming.sportservice.dto.CompetitionDto;
import com.swimming.sportservice.entity.enums.CompetitionStatus;
import com.swimming.sportservice.service.CompetitionService;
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

@WebMvcTest(CompetitionController.class)
class CompetitionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CompetitionService competitionService;

    @Test
    @WithMockUser(roles = "SWIMMER")
    void getAllCompetitions_asSwimmer_shouldReturn200() throws Exception {
        CompetitionDto.Response comp = CompetitionDto.Response.builder()
                .id(1L).name("National Championship")
                .competitionDate(LocalDate.of(2026, 7, 15))
                .location("Tunis").status(CompetitionStatus.UPCOMING)
                .eventCount(0).build();

        when(competitionService.findAll()).thenReturn(List.of(comp));

        mockMvc.perform(get("/api/sport/competitions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("National Championship"));
    }

    @Test
    @WithMockUser(roles = "SWIMMER")
    void createCompetition_asSwimmer_shouldReturn403() throws Exception {
        CompetitionDto.Request request = CompetitionDto.Request.builder()
                .name("Test").competitionDate(LocalDate.now()).location("Test").build();

        mockMvc.perform(post("/api/sport/competitions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createCompetition_asAdmin_shouldReturn201() throws Exception {
        CompetitionDto.Request request = CompetitionDto.Request.builder()
                .name("Winter Cup").competitionDate(LocalDate.of(2026, 12, 1))
                .location("Sousse").build();

        CompetitionDto.Response response = CompetitionDto.Response.builder()
                .id(2L).name("Winter Cup")
                .competitionDate(LocalDate.of(2026, 12, 1))
                .location("Sousse").status(CompetitionStatus.UPCOMING)
                .eventCount(0).build();

        when(competitionService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/sport/competitions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Winter Cup"));
    }
}
