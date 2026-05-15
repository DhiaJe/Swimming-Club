package com.swimclub;

import com.swimclub.entity.Role;
import com.swimclub.entity.User;
import com.swimclub.repository.RoleRepository;
import com.swimclub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create roles if they don't exist
        if (roleRepository.findByName("ADMIN").isEmpty()) {
            Role adminRole = new Role();
            adminRole.setName("ADMIN");
            adminRole.setDescription("Administrator role");
            roleRepository.save(adminRole);
        }

        if (roleRepository.findByName("COACH").isEmpty()) {
            Role coachRole = new Role();
            coachRole.setName("COACH");
            coachRole.setDescription("Coach role");
            roleRepository.save(coachRole);
        }

        if (roleRepository.findByName("SWIMMER").isEmpty()) {
            Role swimmerRole = new Role();
            swimmerRole.setName("SWIMMER");
            swimmerRole.setDescription("Swimmer role");
            roleRepository.save(swimmerRole);
        }

        // Create demo users if they don't exist
        if (userRepository.findByEmail("admin@example.com").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@example.com");
            admin.setFirstName("Admin");
            admin.setLastName("User");
            admin.setPassword(passwordEncoder.encode("password123"));
            admin.setPhoneNumber("+1234567890");
            admin.setAddress("123 Admin Street");
            admin.setIsActive(true);

            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(roleRepository.findByName("ADMIN").get());
            admin.setRoles(adminRoles);

            userRepository.save(admin);
        }

        if (userRepository.findByEmail("coach@example.com").isEmpty()) {
            User coach = new User();
            coach.setEmail("coach@example.com");
            coach.setFirstName("Coach");
            coach.setLastName("User");
            coach.setPassword(passwordEncoder.encode("password123"));
            coach.setPhoneNumber("+1234567891");
            coach.setAddress("456 Coach Avenue");
            coach.setIsActive(true);

            Set<Role> coachRoles = new HashSet<>();
            coachRoles.add(roleRepository.findByName("COACH").get());
            coach.setRoles(coachRoles);

            userRepository.save(coach);
        }

        if (userRepository.findByEmail("swimmer@example.com").isEmpty()) {
            User swimmer = new User();
            swimmer.setEmail("swimmer@example.com");
            swimmer.setFirstName("Swimmer");
            swimmer.setLastName("User");
            swimmer.setPassword(passwordEncoder.encode("password123"));
            swimmer.setPhoneNumber("+1234567892");
            swimmer.setAddress("789 Swimmer Boulevard");
            swimmer.setIsActive(true);

            Set<Role> swimmerRoles = new HashSet<>();
            swimmerRoles.add(roleRepository.findByName("SWIMMER").get());
            swimmer.setRoles(swimmerRoles);

            userRepository.save(swimmer);
        }

        System.out.println("Demo users created successfully!");
    }
}
