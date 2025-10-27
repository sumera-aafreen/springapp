package com.example.sumera.sumera.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MentorConnectionDTO {
    private Long connectionId;
    private Long ideaId;
    private String ideaTitle;
    private String ideaDescription;
    private Long ideaOwnerId;
    private String ideaOwnerUsername;

    private Long mentorId;
    private String mentorUsername;

    private String message;
    private String status;
    private LocalDateTime createdAt;
}
