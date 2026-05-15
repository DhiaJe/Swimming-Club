package org.example.swimmanager.Config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.swimmanager.Entities.SessionStatus;
import org.example.swimmanager.Entities.SessionType;
import org.example.swimmanager.Entities.TrainingSession;
import org.example.swimmanager.Repositories.TrainingSessionRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;


@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final TrainingSessionRepo repo;

    @Override
    public void run(String... args) throws Exception {
        if (repo.count() > 0) {
            log.info("Database already contains data, skipping initialization.");
            return;
        }

        log.info("Enriching database with Tunisian swimmers, coaches and pools...");

        List<String> swimmers = Arrays.asList(
            "Ahmed Ben Salem", "Youssef Trabelsi", "Maryem Ghoula", "Nour El Houda", 
            "Amine Hammami", "Salma Rezgui", "Kais Saidi", "Leila Abidi", 
            "Omar Ayari", "Hana Ben Ammar"
        );

        List<String> coaches = Arrays.asList(
            "Coach Mourad", "Coach Fatma", "Coach Slim", "Coach Zied", "Coach Ines"
        );

        List<String> pools = Arrays.asList(
            "Piscine Olympique d'El Menzah", "Piscine Olympique de Radès", 
            "Piscine du Belvédère", "Piscine de la Marsa", "Piscine de l'Ariana"
        );

        // 1. Create some Individual Sessions (for specific swimmers)
        for (int i = 0; i < swimmers.size(); i++) {
            TrainingSession session = new TrainingSession();
            session.setTitle("Séance Individuelle - " + swimmers.get(i));
            session.setSessionDate(LocalDate.now().plusDays(i + 1));
            session.setStartTime(LocalTime.of(8, 0));
            session.setEndTime(LocalTime.of(9, 30));
            session.setLocation(pools.get(i % pools.size()));
            session.setCoachName(coaches.get(i % coaches.size()));
            session.setSwimmerId((long) (100 + i));
            session.setSwimmerName(swimmers.get(i));
            session.setSessionType(SessionType.TECHNIQUE);
            session.setStatus(SessionStatus.PLANIFIEE);
            repo.save(session);
        }

        // 2. Create some Group Sessions
        List<String> groups = Arrays.asList("Espoirs Tunis", "Avenirs Radès", "Seniors Marsa");
        for (int i = 0; i < groups.size(); i++) {
            TrainingSession session = new TrainingSession();
            session.setTitle("Entraînement Collectif - " + groups.get(i));
            session.setSessionDate(LocalDate.now().plusDays(i + 2));
            session.setStartTime(LocalTime.of(18, 0));
            session.setEndTime(LocalTime.of(20, 0));
            session.setLocation(pools.get(i % pools.size()));
            session.setGroupName(groups.get(i));
            session.setCoachName(coaches.get(i % coaches.size()));
            session.setMaxCapacity(25);
            session.setSessionType(SessionType.ENDURANCE);
            session.setStatus(SessionStatus.PLANIFIEE);
            repo.save(session);
        }

        log.info("Database enriched successfully with {} sessions.", repo.count());
    }
}
