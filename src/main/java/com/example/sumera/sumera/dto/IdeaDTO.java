package com.example.sumera.sumera.dto;

import com.example.sumera.sumera.entity.Idea;
import com.example.sumera.sumera.entity.User;

public class IdeaDTO {
    private Long ideaId;
    private String title;
    private String description;
    private String confidentialityLevel;
    private OwnerDTO owner;

    public IdeaDTO(Idea idea) {
        this.ideaId = idea.getIdeaId();
        this.title = idea.getTitle();
        this.description = idea.getDescription();
        this.confidentialityLevel = idea.getConfidentialityLevel() != null ? idea.getConfidentialityLevel().name() : null;
        User u = idea.getOwner();
        if (u != null) {
            this.owner = new OwnerDTO(u.getUserId(), u.getUsername());
        }
    }

    // Getters and setters
    public Long getIdeaId() { return ideaId; }
    public void setIdeaId(Long ideaId) { this.ideaId = ideaId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getConfidentialityLevel() { return confidentialityLevel; }
    public void setConfidentialityLevel(String confidentialityLevel) { this.confidentialityLevel = confidentialityLevel; }
    public OwnerDTO getOwner() { return owner; }
    public void setOwner(OwnerDTO owner) { this.owner = owner; }

    public static class OwnerDTO {
        private Long userId;
        private String username;

        public OwnerDTO() {}

        public OwnerDTO(Long userId, String username) {
            this.userId = userId;
            this.username = username;
        }

        public Long getUserId() { return userId; }
        public void setUserId(Long userId) { this.userId = userId; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
    }
}
