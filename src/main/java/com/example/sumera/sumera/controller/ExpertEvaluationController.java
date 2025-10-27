package com.example.sumera.sumera.controller;

import com.example.sumera.sumera.dto.ExpertEvaluationDTO;
import com.example.sumera.sumera.entity.ExpertEvaluation;
import com.example.sumera.sumera.dto.ExpertEvaluationResponseDTO;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.service.ExpertEvaluationService;
import com.example.sumera.sumera.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/evaluations")
@RequiredArgsConstructor
public class ExpertEvaluationController {

    private final ExpertEvaluationService service;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<?> submitEvaluation(@Valid @RequestBody ExpertEvaluationDTO dto) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userService.getUserByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        if (user.getRole() != User.UserRole.EXPERT) {
            return ResponseEntity.status(403).body("Only experts can submit evaluations");
        }
        try {
            ExpertEvaluation saved = service.submitEvaluation(dto, username);
            ExpertEvaluationResponseDTO out = new ExpertEvaluationResponseDTO();
            out.setEvaluationId(saved.getEvaluationId());
            out.setIdeaId(saved.getIdea().getIdeaId());
            out.setExpertId(saved.getExpert().getUserId());
            out.setExpertUsername(saved.getExpert().getUsername());
            out.setNovelty(saved.getNovelty());
            out.setSocietalImpact(saved.getSocietalImpact());
            out.setMarketPotential(saved.getMarketPotential());
            out.setFeasibility(saved.getFeasibility());
            out.setScalability(saved.getScalability());
            out.setAverageScore(saved.getAverageScore());
            out.setEvaluatedAt(saved.getEvaluatedAt());
            return ResponseEntity.ok(out);
        } catch (RuntimeException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @GetMapping("/{ideaId}")
    public ResponseEntity<?> getByIdea(@PathVariable Long ideaId) {
        List<ExpertEvaluation> list = service.getByIdea(ideaId);
        List<ExpertEvaluationResponseDTO> resp = list.stream().map(ev -> {
            ExpertEvaluationResponseDTO dto = new ExpertEvaluationResponseDTO();
            dto.setEvaluationId(ev.getEvaluationId());
            dto.setIdeaId(ev.getIdea().getIdeaId());
            dto.setExpertId(ev.getExpert().getUserId());
            dto.setExpertUsername(ev.getExpert().getUsername());
            dto.setNovelty(ev.getNovelty());
            dto.setSocietalImpact(ev.getSocietalImpact());
            dto.setMarketPotential(ev.getMarketPotential());
            dto.setFeasibility(ev.getFeasibility());
            dto.setScalability(ev.getScalability());
            dto.setAverageScore(ev.getAverageScore());
            dto.setEvaluatedAt(ev.getEvaluatedAt());
            return dto;
        }).toList();
        return ResponseEntity.ok(resp);
    }
}
