package com.example.sumera.sumera.service;

import com.example.sumera.sumera.dto.ProgramEventDTO;
import com.example.sumera.sumera.entity.ProgramEvent;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.repository.ProgramEventRepository;
import com.example.sumera.sumera.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProgramEventService {
    private final ProgramEventRepository programEventRepository;
    private final UserRepository userRepository;

    public ProgramEventService(ProgramEventRepository programEventRepository, UserRepository userRepository) {
        this.programEventRepository = programEventRepository;
        this.userRepository = userRepository;
    }

    public ProgramEventDTO toDto(ProgramEvent e) {
        ProgramEventDTO dto = new ProgramEventDTO();
        dto.setEventId(e.getEventId());
        dto.setTitle(e.getTitle());
        dto.setDescription(e.getDescription());
        dto.setPlace(e.getPlace());
        dto.setDateTime(e.getDateTime());
        dto.setRegistrationLink(e.getRegistrationLink());
        dto.setCreatedBy(e.getCreatedBy() != null ? e.getCreatedBy().getUserId() : null);
        dto.setCreatedAt(e.getCreatedAt());
        dto.setUpdatedAt(e.getUpdatedAt());
        return dto;
    }

    public ProgramEvent create(ProgramEventDTO dto, Long creatorUserId) {
        User user = userRepository.findById(creatorUserId).orElseThrow(() -> new RuntimeException("User not found"));
        ProgramEvent e = new ProgramEvent();
        e.setTitle(dto.getTitle());
        e.setDescription(dto.getDescription());
        e.setPlace(dto.getPlace());
        e.setDateTime(dto.getDateTime());
        e.setRegistrationLink(dto.getRegistrationLink());
        e.setCreatedBy(user);
        return programEventRepository.save(e);
    }

    public Optional<ProgramEvent> getById(Long id) {
        return programEventRepository.findById(id);
    }

    public List<ProgramEventDTO> getAll() {
        return programEventRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<ProgramEventDTO> getByCreator(Long userId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
        return programEventRepository.findByCreatedBy(u).stream().map(this::toDto).collect(Collectors.toList());
    }

    public ProgramEvent update(Long id, ProgramEventDTO dto, Long requesterId) {
        ProgramEvent e = programEventRepository.findById(id).orElseThrow(() -> new RuntimeException("Event not found"));
        // ensure requester is creator
        if (e.getCreatedBy() == null || !e.getCreatedBy().getUserId().equals(requesterId)) {
            throw new RuntimeException("Not authorized to update this event");
        }
        e.setTitle(dto.getTitle());
        e.setDescription(dto.getDescription());
        e.setPlace(dto.getPlace());
        e.setDateTime(dto.getDateTime());
        e.setRegistrationLink(dto.getRegistrationLink());
        return programEventRepository.save(e);
    }

    public void delete(Long id, Long requesterId) {
        ProgramEvent e = programEventRepository.findById(id).orElseThrow(() -> new RuntimeException("Event not found"));
        if (e.getCreatedBy() == null || !e.getCreatedBy().getUserId().equals(requesterId)) {
            throw new RuntimeException("Not authorized to delete this event");
        }
        programEventRepository.delete(e);
    }
}
