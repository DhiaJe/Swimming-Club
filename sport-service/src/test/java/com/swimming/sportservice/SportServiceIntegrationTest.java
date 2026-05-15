package com.swimming.sportservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swimming.sportservice.dto.CoachDto;
import com.swimming.sportservice.dto.SwimmerDto;
import com.swimming.sportservice.entity.enums.Gender;
import com.swimming.sportservice.entity.enums.Level;
import com.swimming.sportservice.repository.CoachRepository;
import com.swimming.sportservice.repository.SwimmerRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests using Testcontainers for a real PostgreSQL database.
 * Tests the full stack: Controller → Service → Repository → Database.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SportServiceIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("sport_db")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        // Disable Keycloak JWT validation for integration tests
        registry.add("spring.security.oauth2.resourceserver.jwt.issuer-uri",
                () -> "http://localhost:18080/realms/test");
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CoachRepository coachRepository;

    @Autowired
    private SwimmerRepository swimmerRepository;

    @BeforeEach
    void setUp() {
        // Clean up before each test
        swimmerRepository.deleteAll();
        coachRepository.deleteAll();
    }

    // ─── COACH CRUD ─────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldCreateAndRetrieveCoach() throws Exception {
        CoachDto.Request request = CoachDto.Request.builder()
                .firstName("Ahmed")
                .lastName("Ben Ali")
                .email("ahmed@swimming.tn")
                .phone("+21612345678")
                .specialization("Sprint")
                .build();

        // Create
        MvcResult createResult = mockMvc.perform(post("/api/sport/coaches")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Ahmed"))
                .andExpect(jsonPath("$.email").value("ahmed@swimming.tn"))
                .andReturn();

        // Extract ID from response
        String responseBody = createResult.getResponse().getContentAsString();
        Long coachId = objectMapper.readTree(responseBody).get("id").asLong();

        // Get by ID
        mockMvc.perform(get("/api/sport/coaches/" + coachId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ahmed"))
                .andExpect(jsonPath("$.specialization").value("Sprint"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldUpdateCoach() throws Exception {
        // Create first
        CoachDto.Request create = CoachDto.Request.builder()
                .firstName("Slim").lastName("Trabelsi")
                .email("slim@swimming.tn").build();

        MvcResult result = mockMvc.perform(post("/api/sport/coaches")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        // Update
        CoachDto.Request update = CoachDto.Request.builder()
                .firstName("Slim").lastName("Trabelsi")
                .email("slim.updated@swimming.tn")
                .specialization("Endurance").build();

        mockMvc.perform(put("/api/sport/coaches/" + id)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(update)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("slim.updated@swimming.tn"))
                .andExpect(jsonPath("$.specialization").value("Endurance"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDeleteCoach() throws Exception {
        CoachDto.Request create = CoachDto.Request.builder()
                .firstName("ToDelete").lastName("Coach")
                .email("delete@swimming.tn").build();

        MvcResult result = mockMvc.perform(post("/api/sport/coaches")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(create)))
                .andExpect(status().isCreated())
                .andReturn();

        Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/sport/coaches/" + id).with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/sport/coaches/" + id))
                .andExpect(status().isNotFound());
    }

    // ─── SWIMMER CRUD ───────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldCreateSwimmerWithCoach() throws Exception {
        // Create coach first
        CoachDto.Request coachReq = CoachDto.Request.builder()
                .firstName("Coach").lastName("Test")
                .email("coach@swimming.tn").build();

        MvcResult coachResult = mockMvc.perform(post("/api/sport/coaches")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(coachReq)))
                .andExpect(status().isCreated())
                .andReturn();

        Long coachId = objectMapper.readTree(coachResult.getResponse().getContentAsString()).get("id").asLong();

        // Create swimmer assigned to coach
        SwimmerDto.Request swimmerReq = SwimmerDto.Request.builder()
                .firstName("Yassine").lastName("Mansouri")
                .email("yassine@swimming.tn")
                .dateOfBirth(LocalDate.of(2002, 6, 15))
                .gender(Gender.MALE)
                .level(Level.ADVANCED)
                .coachId(coachId)
                .build();

        mockMvc.perform(post("/api/sport/swimmers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(swimmerReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("Yassine"))
                .andExpect(jsonPath("$.coachId").value(coachId))
                .andExpect(jsonPath("$.level").value("ADVANCED"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectDuplicateEmail() throws Exception {
        SwimmerDto.Request req = SwimmerDto.Request.builder()
                .firstName("Dup1").lastName("Test")
                .email("dup@swimming.tn")
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .gender(Gender.FEMALE).level(Level.BEGINNER).build();

        mockMvc.perform(post("/api/sport/swimmers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated());

        // Same email again
        SwimmerDto.Request dup = SwimmerDto.Request.builder()
                .firstName("Dup2").lastName("Test")
                .email("dup@swimming.tn")
                .dateOfBirth(LocalDate.of(2001, 2, 2))
                .gender(Gender.MALE).level(Level.BEGINNER).build();

        mockMvc.perform(post("/api/sport/swimmers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dup)))
                .andExpect(status().isConflict());
    }

    // ─── ROLE-BASED ACCESS ──────────────────────────

    @Test
    @WithMockUser(roles = "SWIMMER")
    void swimmer_shouldNotAccessCoachEndpoints() throws Exception {
        mockMvc.perform(get("/api/sport/swimmers"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COACH")
    void coach_shouldNotDeleteSwimmers() throws Exception {
        mockMvc.perform(delete("/api/sport/swimmers/1").with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "COACH")
    void coach_shouldNotCreateCompetitions() throws Exception {
        mockMvc.perform(post("/api/sport/competitions")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    // ─── VALIDATION ─────────────────────────────────

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRejectInvalidSwimmer() throws Exception {
        // Missing required fields
        String invalidJson = """
                {
                    "firstName": "",
                    "email": "not-an-email"
                }
                """;

        mockMvc.perform(post("/api/sport/swimmers")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldReturn404ForNonExistentResource() throws Exception {
        mockMvc.perform(get("/api/sport/swimmers/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());
    }
}
