package com.example.sumera.sumera.controller;

import com.example.sumera.sumera.dto.IdeaDTO;
import com.example.sumera.sumera.entity.Idea;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.service.IdeaService;
import com.example.sumera.sumera.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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
@RequestMapping("/api/ideas")
@RequiredArgsConstructor
@Tag(name = "Idea Management", description = "APIs for managing startup ideas")
public class IdeaController {

    private static final Logger log = LoggerFactory.getLogger(IdeaController.class);

    private final IdeaService ideaService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<?> submitIdea(@RequestBody Idea idea) {
        try {
            if (idea.getOwner() == null || idea.getOwner().getUserId() == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "owner.userId is required"));
            }
            Long ownerId = idea.getOwner().getUserId();
            User owner = userService.getUserById(ownerId).orElse(null);
            if (owner == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "owner not found for id=" + ownerId));
            }
            idea.setOwner(owner);
            Idea createdIdea = ideaService.createIdea(idea);
            return ResponseEntity.status(HttpStatus.CREATED).body(new IdeaDTO(createdIdea));
        } catch (Exception e) {
            log.error("Error creating idea", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }

    @GetMapping("/investor-accessible")
    @Operation(summary = "Get investor accessible ideas")
    @ApiResponses(value = { @ApiResponse(responseCode = "200", description = "Investor accessible ideas retrieved") })
    public ResponseEntity<List<IdeaDTO>> getInvestorAccessibleIdeas() {
        List<Idea> ideas = ideaService.getIdeasForInvestors();
        List<IdeaDTO> dtos = ideas.stream().map(IdeaDTO::new).toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/public")
    public ResponseEntity<List<IdeaDTO>> getPublicIdeas() {
        List<Idea> ideas = ideaService.getPublicIdeas();
        List<IdeaDTO> dtos = ideas.stream().map(IdeaDTO::new).toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping
    public ResponseEntity<List<IdeaDTO>> getAllIdeas(
            @RequestParam(required = false) Idea.ConfidentialityLevel confidentialityLevel,
            @RequestParam(required = false) String stage,
            @RequestParam(required = false) String targetMarket) {

        List<Idea> ideas;
        if (confidentialityLevel != null) {
            ideas = ideaService.getIdeasByConfidentialityLevel(confidentialityLevel);
        } else if (stage != null) {
            ideas = ideaService.getIdeasByStage(stage);
        } else if (targetMarket != null) {
            ideas = ideaService.getIdeasByTargetMarket(targetMarket);
        } else {
            ideas = ideaService.getAllIdeas();
        }

        List<IdeaDTO> dtos = ideas.stream().map(IdeaDTO::new).toList();
        return ResponseEntity.ok(dtos);
    }

    // Return ideas for the currently authenticated user
    @GetMapping("/me")
    public ResponseEntity<List<IdeaDTO>> getMyIdeas() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String username = null;
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            } else if (principal instanceof String) {
                username = (String) principal;
            }
            if (username == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            Long userId = userOpt.get().getUserId();
            List<Idea> myIdeas = ideaService.getIdeasByOwner(userId);
            List<IdeaDTO> dtos = myIdeas.stream().map(IdeaDTO::new).toList();
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            log.error("Error getting my ideas", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    // Return ideas for a specific owner by userId (useful for Postman testing)
    @GetMapping("/owner/{userId}")
    public ResponseEntity<List<IdeaDTO>> getIdeasByOwner(@PathVariable Long userId) {
        List<Idea> ideasByOwner = ideaService.getIdeasByOwner(userId);
        List<IdeaDTO> dtos = ideasByOwner.stream().map(IdeaDTO::new).toList();
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<IdeaDTO> getIdea(@PathVariable Long id) {
        Optional<Idea> ideaOpt = ideaService.getIdeaById(id);
        return ideaOpt.map(i -> ResponseEntity.ok(new IdeaDTO(i)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateIdea(@PathVariable Long id, @RequestBody Idea ideaPayload) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String username = null;
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            } else if (principal instanceof String) {
                username = (String) principal;
            }
            
            if (username == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            Long userId = userOpt.get().getUserId();

            Optional<Idea> ideaOpt = ideaService.getIdeaById(id);
            if (ideaOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            Idea existing = ideaOpt.get();
            if (existing.getOwner() == null || !existing.getOwner().getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Only the owner can update this idea"));
            }

            if (ideaPayload.getTitle() != null)
                existing.setTitle(ideaPayload.getTitle());
            if (ideaPayload.getDescription() != null)
                existing.setDescription(ideaPayload.getDescription());
            if (ideaPayload.getConfidentialityLevel() != null)
                existing.setConfidentialityLevel(ideaPayload.getConfidentialityLevel());
            if (ideaPayload.getStage() != null)
                existing.setStage(ideaPayload.getStage());
            if (ideaPayload.getTargetMarket() != null)
                existing.setTargetMarket(ideaPayload.getTargetMarket());
            if (ideaPayload.getBusinessModel() != null)
                existing.setBusinessModel(ideaPayload.getBusinessModel());
            if (ideaPayload.getProblemStatement() != null)
                existing.setProblemStatement(ideaPayload.getProblemStatement());
            if (ideaPayload.getSolution() != null)
                existing.setSolution(ideaPayload.getSolution());

            Idea updated = ideaService.updateIdea(existing);
            return ResponseEntity.ok(new IdeaDTO(updated));
        } catch (Exception e) {
            log.error("Error updating idea", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteIdea(@PathVariable Long id) {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            String username = null;
            if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
                username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
            } else if (principal instanceof String) {
                username = (String) principal;
            }
            if (username == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            Optional<User> userOpt = userService.getUserByUsername(username);
            if (userOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }
            Long userId = userOpt.get().getUserId();

            Optional<Idea> ideaOpt = ideaService.getIdeaById(id);
            if (ideaOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            Idea existing = ideaOpt.get();
            if (existing.getOwner() == null || !existing.getOwner().getUserId().equals(userId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Only the owner can delete this idea"));
            }

            ideaService.deleteIdea(id);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            log.error("Error deleting idea", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }
}
