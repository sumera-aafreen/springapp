package com.example.sumera.sumera.dto;

import lombok.Data;

@Data
public class ExpertEvaluationDTO {
    private Long ideaId;
    private Long expertId; // optional on submit; server will derive expert from token
    private Integer novelty;
    private Integer societalImpact;
    private Integer marketPotential;
    private Integer feasibility;
    private Integer scalability;
}
