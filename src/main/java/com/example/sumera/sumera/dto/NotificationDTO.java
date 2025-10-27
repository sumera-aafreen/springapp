package com.example.sumera.sumera.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class NotificationDTO {
    private Long id;
    private Long recipientId;
    private String message;
    private boolean read;
    private LocalDateTime createdAt;
}
