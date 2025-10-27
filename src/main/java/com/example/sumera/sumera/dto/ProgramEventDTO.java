package com.example.sumera.sumera.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProgramEventDTO {
    private Long eventId;
    private String title;
    private String description;
    private String place;
    private LocalDateTime dateTime;
    private String registrationLink;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
