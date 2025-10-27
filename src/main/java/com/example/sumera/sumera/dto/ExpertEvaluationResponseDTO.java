package com.example.sumera.sumera.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExpertEvaluationResponseDTO {
    private Long evaluationId;
    private Long ideaId;
    private Long expertId;
    private String expertUsername;
    private Integer novelty;
    private Integer societalImpact;
    private Integer marketPotential;
    private Integer feasibility;
    private Integer scalability;
    private Double averageScore;
    private LocalDateTime evaluatedAt;
}
