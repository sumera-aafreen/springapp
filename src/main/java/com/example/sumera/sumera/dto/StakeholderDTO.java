package com.example.sumera.sumera.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StakeholderDTO {
    private Long stakeholderId;
    private Long userId;
    private String username;
    private String email;
    private String contactInfo;
    private String message;
    private String relationship;
    private Integer engagementLevel;
    private LocalDateTime createdAt;
    private Long ideaId; // parsed from relationship if present
}
