package com.example.sumera.sumera.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.sumera.sumera.dto.StakeholderDTO;
import com.example.sumera.sumera.entity.Stakeholder;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.service.StakeholderService;
import com.example.sumera.sumera.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

/**
 * StakeholderController provides minimal endpoints to support "express
 * interest" flows.
 */
@RestController
@RequestMapping("/api/stakeholders")
@RequiredArgsConstructor
public class StakeholderController {

    private final StakeholderService stakeholderService;
    private final UserService userService;

    @PostMapping("/interest")
    public ResponseEntity<?> expressInterest(@RequestBody StakeholderDTO body) {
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
            User investor = userService.getUserByUsername(username).orElse(null);
            if (investor == null)
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();

            Long ideaId = body.getIdeaId();
            String contactInfo = body.getContactInfo();
            String message = body.getMessage();

            Stakeholder created = stakeholderService.createInvestorInterest(ideaId, investor, contactInfo, message);
            return ResponseEntity.status(HttpStatus.CREATED).body(stakeholderService.toDto(created));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(List.of());
        }
    }

    // For investors to view their expressed interests
    @GetMapping("/mine")
    public ResponseEntity<List<StakeholderDTO>> myInterests() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = null;
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
        } else if (principal instanceof String) {
            username = (String) principal;
        }
        if (username == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        User user = userService.getUserByUsername(username).orElse(null);
        if (user == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        List<Stakeholder> list = stakeholderService.findByInvestorUserId(user.getUserId());
        return ResponseEntity.ok(stakeholderService.toDtoList(list));
    }

    // For idea owners to see received interests
    @GetMapping("/received")
    public ResponseEntity<List<StakeholderDTO>> receivedForOwner() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        String username = null;
        if (principal instanceof org.springframework.security.core.userdetails.UserDetails) {
            username = ((org.springframework.security.core.userdetails.UserDetails) principal).getUsername();
        } else if (principal instanceof String) {
            username = (String) principal;
        }
        if (username == null)
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        User user = userService.getUserByUsername(username).orElse(null);
        if (user == null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        List<Stakeholder> list = stakeholderService.findInterestsReceivedForOwner(user.getUserId());
        return ResponseEntity.ok(stakeholderService.toDtoList(list));
    }

    // Optional: list by idea id
    @GetMapping("/by-idea/{ideaId}")
    public ResponseEntity<List<StakeholderDTO>> byIdea(@PathVariable Long ideaId) {
        List<Stakeholder> list = stakeholderService.findByIdeaId(ideaId);
        return ResponseEntity.ok(stakeholderService.toDtoList(list));
    }

}
