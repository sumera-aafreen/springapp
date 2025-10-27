package com.example.sumera.sumera.controller;

import com.example.sumera.sumera.dto.ProgramEventDTO;
import com.example.sumera.sumera.entity.ProgramEvent;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.service.ProgramEventService;
import com.example.sumera.sumera.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Programs / Events", description = "APIs for program organisers to manage events")
public class ProgramEventController {

    private static final Logger log = LoggerFactory.getLogger(ProgramEventController.class);

    private final ProgramEventService programEventService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<?> createEvent(@RequestBody ProgramEventDTO dto) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String username = null;
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            } else if (principal instanceof String) {
                username = (String) principal;
            }
            if (username == null)
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty())
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            User user = userOpt.get();
            if (user.getRole() == null || user.getRole() != User.UserRole.PROGRAM_ORGANISER) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Only program organisers can create events"));
            }
            ProgramEvent created = programEventService.create(dto, user.getUserId());
            return ResponseEntity.status(HttpStatus.CREATED).body(programEventService.toDto(created));
        } catch (Exception e) {
            log.error("Error creating event", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }

    @GetMapping
    public ResponseEntity<List<ProgramEventDTO>> getAllEvents() {
        return ResponseEntity.ok(programEventService.getAll());
    }

    @GetMapping("/me")
    public ResponseEntity<List<ProgramEventDTO>> getMyEvents() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String username = null;
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            } else if (principal instanceof String) {
                username = (String) principal;
            }
            if (username == null)
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty())
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            return ResponseEntity.ok(programEventService.getByCreator(userOpt.get().getUserId()));
        } catch (Exception e) {
            log.error("Error getting my events", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProgramEventDTO> getEvent(@PathVariable Long id) {
        Optional<ProgramEvent> opt = programEventService.getById(id);
        return opt.map(e -> ResponseEntity.ok(programEventService.toDto(e))).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateEvent(@PathVariable Long id, @RequestBody ProgramEventDTO dto) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String username = null;
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            } else if (principal instanceof String) {
                username = (String) principal;
            }
            if (username == null)
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty())
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            User user = userOpt.get();
            if (user.getRole() == null || user.getRole() != User.UserRole.PROGRAM_ORGANISER) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Only program organisers can update events"));
            }
            ProgramEvent updated = programEventService.update(id, dto, user.getUserId());
            return ResponseEntity.ok(programEventService.toDto(updated));
        } catch (RuntimeException re) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", re.getMessage()));
        } catch (Exception e) {
            log.error("Error updating event", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEvent(@PathVariable Long id) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String username = null;
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            } else if (principal instanceof String) {
                username = (String) principal;
            }
            if (username == null)
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty())
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            User user = userOpt.get();
            if (user.getRole() == null || user.getRole() != User.UserRole.PROGRAM_ORGANISER) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Only program organisers can delete events"));
            }
            programEventService.delete(id, user.getUserId());
            return ResponseEntity.noContent().build();
        } catch (RuntimeException re) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", re.getMessage()));
        } catch (Exception e) {
            log.error("Error deleting event", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }
}
