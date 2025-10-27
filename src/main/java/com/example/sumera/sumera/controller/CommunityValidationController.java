package com.example.sumera.sumera.controller;

import com.example.sumera.sumera.entity.CommunityValidation;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.service.CommunityValidationService;
import com.example.sumera.sumera.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/validation")
@RequiredArgsConstructor
@Tag(name = "Community Validation", description = "APIs for community validation and feedback")
public class CommunityValidationController {
    
    private final CommunityValidationService communityValidationService;
    private final UserService userService;
    
    @PostMapping("/submit")
    @Operation(summary = "Submit validation feedback", description = "Submit validation feedback for an idea")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Validation submitted successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<?> submitValidation(@RequestBody ValidationRequest request) {
        try {
            Long currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Unauthorized"));
            }
            
            CommunityValidation validation = communityValidationService.submitValidation(
                request.getProjectId(), currentUserId, request.getValidationType(),
                request.getResponses(), request.getRating(), request.getFeedback(), request.getDemographics());
            
            if (validation != null) {
                return ResponseEntity.status(HttpStatus.CREATED).body(validation);
            } else {
                return ResponseEntity.badRequest().body(Map.of("message", "Invalid project or validator"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }
    
    @GetMapping("/my-validations")
    @Operation(summary = "Get my validations", description = "Get all validations submitted by current user")
    public ResponseEntity<List<CommunityValidation>> getMyValidations() {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        List<CommunityValidation> validations = communityValidationService.getCommunityValidationsByValidator(currentUserId);
        return ResponseEntity.ok(validations);
    }
    
    @GetMapping("/project/{projectId}")
    @Operation(summary = "Get project validations", description = "Get all validations for a specific project")
    public ResponseEntity<List<CommunityValidation>> getProjectValidations(@PathVariable Long projectId) {
        List<CommunityValidation> validations = communityValidationService.getCommunityValidationsByProject(projectId);
        return ResponseEntity.ok(validations);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get validation by ID", description = "Get validation details by ID")
    public ResponseEntity<CommunityValidation> getValidationById(@PathVariable Long id) {
        Optional<CommunityValidation> validation = communityValidationService.getCommunityValidationById(id);
        return validation.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete validation", description = "Delete a validation")
    public ResponseEntity<Void> deleteValidation(@PathVariable Long id) {
        communityValidationService.deleteCommunityValidation(id);
        return ResponseEntity.noContent().build();
    }
    
    private Long getCurrentUserId() {
        try {
            String username = SecurityContextHolder.getContext().getAuthentication().getName();
            if (username == null) return null;
            Optional<User> userOpt = userService.getUserByUsername(username);
            return userOpt.map(User::getUserId).orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
    
    @Data
    public static class ValidationRequest {
        private Long projectId;
        private String validationType;
        private String responses;
        private Integer rating;
        private String feedback;
        private String demographics;
    }
}
