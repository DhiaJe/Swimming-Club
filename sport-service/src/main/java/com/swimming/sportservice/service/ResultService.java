package com.swimming.sportservice.service;

import com.swimming.sportservice.dto.ResultDto;
import com.swimming.sportservice.entity.Registration;
import com.swimming.sportservice.entity.Result;
import com.swimming.sportservice.exception.DuplicateResourceException;
import com.swimming.sportservice.exception.ResourceNotFoundException;
import com.swimming.sportservice.mapper.EntityMapper;
import com.swimming.sportservice.repository.RegistrationRepository;
import com.swimming.sportservice.repository.ResultRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ResultService {

    private final ResultRepository resultRepository;
    private final RegistrationRepository registrationRepository;
    private final EntityMapper mapper;

    @Transactional(readOnly = true)
    public List<ResultDto.Response> findAll() {
        return resultRepository.findAll().stream()
                .map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ResultDto.Response findById(Long id) {
        Result r = resultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Result", "id", id));
        return mapper.toDto(r);
    }

    @Transactional(readOnly = true)
    public List<ResultDto.Response> findBySwimmerId(Long swimmerId) {
        return resultRepository.findBySwimmerId(swimmerId).stream()
                .map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ResultDto.Response> findByEventId(Long eventId) {
        return resultRepository.findByEventIdOrderByTime(eventId).stream()
                .map(mapper::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ResultDto.Response> findByCompetitionId(Long competitionId) {
        return resultRepository.findByCompetitionId(competitionId).stream()
                .map(mapper::toDto).collect(Collectors.toList());
    }

    public ResultDto.Response create(ResultDto.Request request) {
        log.info("Creating result for registration {}", request.getRegistrationId());
        Registration reg = registrationRepository.findById(request.getRegistrationId())
                .orElseThrow(() -> new ResourceNotFoundException("Registration", "id", request.getRegistrationId()));
        if (resultRepository.findByRegistrationId(request.getRegistrationId()).isPresent()) {
            throw new DuplicateResourceException("Result already exists for this registration");
        }
        Result result = Result.builder()
                .registration(reg)
                .timeInMillis(request.getTimeInMillis())
                .rank(request.getRank())
                .points(request.getPoints())
                .build();
        Result saved = resultRepository.save(result);
        return mapper.toDto(saved);
    }

    public ResultDto.Response update(Long id, ResultDto.Request request) {
        Result result = resultRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Result", "id", id));
        result.setTimeInMillis(request.getTimeInMillis());
        result.setRank(request.getRank());
        result.setPoints(request.getPoints());
        Result updated = resultRepository.save(result);
        return mapper.toDto(updated);
    }

    public void delete(Long id) {
        if (!resultRepository.existsById(id)) {
            throw new ResourceNotFoundException("Result", "id", id);
        }
        resultRepository.deleteById(id);
    }
}
