package com.example.sumera.sumera.controller;

import com.example.sumera.sumera.service.NotificationService;
import com.example.sumera.sumera.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<List<com.example.sumera.sumera.dto.NotificationDTO>> getMyNotifications() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        var userOpt = userService.getUserByUsername(username);
        if (userOpt.isEmpty())
            return ResponseEntity.status(401).build();
        var list = notificationService.getNotificationsForUser(userOpt.get().getUserId());
        var dtos = list.stream().map(n -> new com.example.sumera.sumera.dto.NotificationDTO(
                n.getId(), n.getRecipient() != null ? n.getRecipient().getUserId() : null, n.getMessage(), n.isRead(),
                n.getCreatedAt())).toList();
        return ResponseEntity.ok(dtos);
    }
}
