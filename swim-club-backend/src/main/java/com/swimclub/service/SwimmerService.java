package com.swimclub.service;

import com.swimclub.dto.SwimmerDTO;
import com.swimclub.entity.Swimmer;
import com.swimclub.entity.User;
import com.swimclub.repository.SwimmerRepository;
import com.swimclub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SwimmerService {

    @Autowired
    private SwimmerRepository swimmerRepository;

    @Autowired
    private UserRepository userRepository;

    // CREATE
    public SwimmerDTO createSwimmer(SwimmerDTO dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Swimmer swimmer = new Swimmer();
        mapDTOToEntity(dto, swimmer, user);

        Swimmer savedSwimmer = swimmerRepository.save(swimmer);
        return mapEntityToDTO(savedSwimmer);
    }

    // READ
    public SwimmerDTO getSwimmerById(Long id) {
        Swimmer swimmer = swimmerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Swimmer not found with id: " + id));
        return mapEntityToDTO(swimmer);
    }

    public List<SwimmerDTO> getAllSwimmers() {
        return swimmerRepository.findAll()
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }

    public List<SwimmerDTO> getSwimmersByUserId(Long userId) {
        return swimmerRepository.findByUserId(userId)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }

    public List<SwimmerDTO> getSwimmersByLevel(String level) {
        return swimmerRepository.findByLevel(level)
                .stream()
                .map(this::mapEntityToDTO)
                .collect(Collectors.toList());
    }

    // UPDATE
    public SwimmerDTO updateSwimmer(Long id, SwimmerDTO dto) {
        Swimmer swimmer = swimmerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Swimmer not found with id: " + id));

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        mapDTOToEntity(dto, swimmer, user);
        Swimmer updatedSwimmer = swimmerRepository.save(swimmer);

        return mapEntityToDTO(updatedSwimmer);
    }

    // DELETE
    public void deleteSwimmer(Long id) {
        Swimmer swimmer = swimmerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Swimmer not found with id: " + id));

        // Remove from all sessions
        swimmer.getSessions().clear();

        // Remove from all competitions
        swimmer.getCompetitions().clear();

        swimmerRepository.delete(swimmer);
    }

    // Helper methods
    private SwimmerDTO mapEntityToDTO(Swimmer swimmer) {
        return SwimmerDTO.builder()
                .id(swimmer.getId())
                .registrationNumber(swimmer.getRegistrationNumber())
                .level(swimmer.getLevel())
                .category(swimmer.getCategory())
                .dateOfBirth(swimmer.getDateOfBirth())
                .medicalRecordPath(swimmer.getMedicalRecordPath())
                .isActive(swimmer.getIsActive())
                .userId(swimmer.getUser().getId())
                .userFirstName(swimmer.getUser().getFirstName())
                .userLastName(swimmer.getUser().getLastName())
                .build();
    }

    private void mapDTOToEntity(SwimmerDTO dto, Swimmer swimmer, User user) {
        swimmer.setRegistrationNumber(dto.getRegistrationNumber());
        swimmer.setLevel(dto.getLevel());
        swimmer.setCategory(dto.getCategory());
        swimmer.setDateOfBirth(dto.getDateOfBirth());
        swimmer.setMedicalRecordPath(dto.getMedicalRecordPath());
        if (dto.getIsActive() != null) {
            swimmer.setIsActive(dto.getIsActive());
        }
        swimmer.setUser(user);
    }
}
