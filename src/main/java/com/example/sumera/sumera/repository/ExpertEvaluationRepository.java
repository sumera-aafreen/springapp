package com.example.sumera.sumera.repository;

import com.example.sumera.sumera.entity.ExpertEvaluation;
import com.example.sumera.sumera.entity.Idea;
import com.example.sumera.sumera.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpertEvaluationRepository extends JpaRepository<ExpertEvaluation, Long> {
    List<ExpertEvaluation> findByIdea(Idea idea);

    Optional<ExpertEvaluation> findByIdeaAndExpert(Idea idea, User expert);
}
