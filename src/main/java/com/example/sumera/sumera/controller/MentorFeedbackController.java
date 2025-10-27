package com.example.sumera.sumera.controller;

import com.example.sumera.sumera.entity.MentorFeedback;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.service.MentorFeedbackService;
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
@RequestMapping("/api/mentor")
@RequiredArgsConstructor
@Tag(name = "Mentor Feedback", description = "APIs for mentor feedback and guidance")
public class MentorFeedbackController {
    
    private final MentorFeedbackService mentorFeedbackService;
    private final UserService userService;
    
    @PostMapping("/feedback")
    @Operation(summary = "Submit mentor feedback", description = "Submit mentor feedback for an idea")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Feedback submitted successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data")
    })
    public ResponseEntity<?> submitMentorFeedback(@RequestBody MentorFeedbackRequest request) {
        try {
            Long currentUserId = getCurrentUserId();
            if (currentUserId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Unauthorized"));
            }
            
            MentorFeedback feedback = mentorFeedbackService.submitMentorFeedback(
                request.getIdeaId(), currentUserId, request.getFeedbackType(),
                request.getRating(), request.getComments(), request.getRecommendations(),
                request.getStrengths(), request.getWeaknesses(), request.getNextSteps());
            
            if (feedback != null) {
                return ResponseEntity.status(HttpStatus.CREATED).body(feedback);
            } else {
                return ResponseEntity.badRequest().body(Map.of("message", "Invalid idea or mentor"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Internal server error"));
        }
    }
    
    @GetMapping("/my-feedback")
    @Operation(summary = "Get my mentor feedback", description = "Get all feedback submitted by current mentor")
    public ResponseEntity<List<MentorFeedback>> getMyFeedback() {
        Long currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        List<MentorFeedback> feedbacks = mentorFeedbackService.getMentorFeedbacksByMentor(currentUserId);
        return ResponseEntity.ok(feedbacks);
    }
    
    @GetMapping("/idea/{ideaId}")
    @Operation(summary = "Get idea mentor feedback", description = "Get all mentor feedback for a specific idea")
    public ResponseEntity<List<MentorFeedback>> getIdeaFeedback(@PathVariable Long ideaId) {
        List<MentorFeedback> feedbacks = mentorFeedbackService.getMentorFeedbacksByIdea(ideaId);
        return ResponseEntity.ok(feedbacks);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get mentor feedback by ID", description = "Get mentor feedback details by ID")
    public ResponseEntity<MentorFeedback> getFeedbackById(@PathVariable Long id) {
        Optional<MentorFeedback> feedback = mentorFeedbackService.getMentorFeedbackById(id);
        return feedback.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete mentor feedback", description = "Delete a mentor feedback")
    public ResponseEntity<Void> deleteFeedback(@PathVariable Long id) {
        mentorFeedbackService.deleteMentorFeedback(id);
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
    public static class MentorFeedbackRequest {
        private Long ideaId;
        private String feedbackType;
        private Integer rating;
        private String comments;
        private String recommendations;
        private String strengths;
        private String weaknesses;
        private String nextSteps;
    }
}
