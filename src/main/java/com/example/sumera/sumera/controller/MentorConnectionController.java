package com.example.sumera.sumera.controller;

import com.example.sumera.sumera.entity.MentorConnection;
import com.example.sumera.sumera.dto.MentorConnectionDTO;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.service.MentorConnectionService;
import com.example.sumera.sumera.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/mentor/connections")
@RequiredArgsConstructor
public class MentorConnectionController {

    private final MentorConnectionService connectionService;
    private final UserService userService;
    private static final Logger log = LoggerFactory.getLogger(MentorConnectionController.class);

    @PostMapping
    @Operation(summary = "Mentor sends connection request to entrepreneur")
    public ResponseEntity<?> sendConnection(@RequestBody MentorConnectionRequest request) {
        Long mentorId = getCurrentUserId();
        if (mentorId == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        try {
            MentorConnection connection = connectionService.sendRequest(mentorId, request.getIdeaId(),
                    request.getMessage());
            MentorConnectionDTO dto = toDto(connection);
            return ResponseEntity.status(HttpStatus.CREATED).body(dto);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", e.getMessage()));
        }
    }

    @GetMapping("/my-requests")
    @Operation(summary = "Get all requests sent by the mentor")
    public ResponseEntity<List<MentorConnectionDTO>> getMyRequests() {
        Long mentorId = getCurrentUserId();
        if (mentorId == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        var list = connectionService.getMentorRequests(mentorId);
        var dtos = list.stream().map(this::toDto).toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/received")
    @Operation(summary = "Get all requests received by entrepreneur")
    public ResponseEntity<List<MentorConnectionDTO>> getReceivedRequests() {
        Long ownerId = getCurrentUserId();
        if (ownerId == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        var list = connectionService.getRequestsForEntrepreneur(ownerId);
        var dtos = list.stream().map(this::toDto).toList();
        return ResponseEntity.ok(dtos);
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Update mentor request status (ACCEPTED/REJECTED)")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
        String caller = "unknown";
        try {
            caller = SecurityContextHolder.getContext().getAuthentication().getName();
        } catch (Exception ignored) {
        }
        log.info("updateStatus called by user='{}' connectionId={} status={}", caller, id, status);
        try {
            MentorConnection.ConnectionStatus newStatus = MentorConnection.ConnectionStatus
                    .valueOf(status.toUpperCase());
            Long requester = getCurrentUserId();
            log.info("Resolved requesterId={} for user='{}'", requester, caller);
            Optional<MentorConnection> updated = connectionService.updateStatus(id, newStatus, requester);
            log.info("updateStatus result present={}", updated.isPresent());
            return updated.<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (IllegalArgumentException e) {
            log.warn("Invalid status provided: {} by user='{}'", status, caller);
            return ResponseEntity.badRequest().body(Map.of("message", "Invalid status"));
        } catch (SecurityException se) {
            log.warn("SecurityException while updating status: {} by user='{}'", se.getMessage(), caller);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("message", se.getMessage()));
        }
    }

    private Long getCurrentUserId() {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            Optional<User> userOpt = userService.getUserByUsername(username);
            return userOpt.map(User::getUserId).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    @Data
    public static class MentorConnectionRequest {
        private Long ideaId;
        private String message;
    }

    private MentorConnectionDTO toDto(MentorConnection c) {
        MentorConnectionDTO d = new MentorConnectionDTO();
        d.setConnectionId(c.getConnectionId());
        if (c.getIdea() != null) {
            d.setIdeaId(c.getIdea().getIdeaId());
            d.setIdeaTitle(c.getIdea().getTitle());
            d.setIdeaDescription(c.getIdea().getDescription());
            if (c.getIdea().getOwner() != null) {
                d.setIdeaOwnerId(c.getIdea().getOwner().getUserId());
                d.setIdeaOwnerUsername(c.getIdea().getOwner().getUsername());
            }
        }
        if (c.getMentor() != null) {
            d.setMentorId(c.getMentor().getUserId());
            d.setMentorUsername(c.getMentor().getUsername());
        }
        d.setMessage(c.getMessage());
        d.setStatus(c.getStatus() != null ? c.getStatus().name() : null);
        d.setCreatedAt(c.getCreatedAt());
        return d;
    }
}
