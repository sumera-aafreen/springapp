package com.example.sumera.sumera.repository;

import com.example.sumera.sumera.entity.Idea;
import com.example.sumera.sumera.entity.Idea.ConfidentialityLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IdeaRepository extends JpaRepository<Idea, Long> {

    // Fetch all ideas of a specific owner
    List<Idea> findByOwnerUserId(Long userId);

    // Fetch all ideas with a given confidentiality level
    List<Idea> findByConfidentialityLevel(ConfidentialityLevel level);

    // Fetch ideas by stage
    List<Idea> findByStage(String stage);

    // Fetch ideas by target market containing string
    List<Idea> findByTargetMarketContaining(String market);

    // Fetch ideas for investors, eager fetch owner to avoid lazy loading issues
    @Query("SELECT i FROM Idea i JOIN FETCH i.owner WHERE i.confidentialityLevel IN :levels")
    List<Idea> findByConfidentialityLevelIn(@Param("levels") List<ConfidentialityLevel> levels);

    // Fetch all ideas
    List<Idea> findAll();
}
