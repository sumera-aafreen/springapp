package com.example.sumera.sumera.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "expert_evaluations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpertEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "evaluation_id")
    private Long evaluationId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "idea_id", nullable = false)
    private Idea idea;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expert_id", nullable = false)
    private User expert;

    @Min(0)
    @Max(10)
    @Column(name = "novelty", nullable = false)
    private Integer novelty;

    @Min(0)
    @Max(10)
    @Column(name = "societal_impact", nullable = false)
    private Integer societalImpact;

    @Min(0)
    @Max(10)
    @Column(name = "market_potential", nullable = false)
    private Integer marketPotential;

    @Min(0)
    @Max(10)
    @Column(name = "feasibility", nullable = false)
    private Integer feasibility;

    @Min(0)
    @Max(10)
    @Column(name = "scalability", nullable = false)
    private Integer scalability;

    @Column(name = "average_score")
    private Double averageScore;

    @CreationTimestamp
    @Column(name = "evaluated_at", nullable = false, updatable = false)
    private LocalDateTime evaluatedAt;
}
