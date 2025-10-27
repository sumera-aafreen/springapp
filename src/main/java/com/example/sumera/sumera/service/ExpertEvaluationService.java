package com.example.sumera.sumera.service;

import com.example.sumera.sumera.dto.ExpertEvaluationDTO;
import com.example.sumera.sumera.entity.ExpertEvaluation;
import com.example.sumera.sumera.entity.Idea;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.repository.ExpertEvaluationRepository;
import com.example.sumera.sumera.repository.IdeaRepository;
import com.example.sumera.sumera.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpertEvaluationService {

    private final ExpertEvaluationRepository repository;
    private final IdeaRepository ideaRepository;
    private final UserService userService;

    @Transactional
    public ExpertEvaluation submitEvaluation(ExpertEvaluationDTO dto, String expertUsername) {
        Idea idea = ideaRepository.findById(dto.getIdeaId()).orElseThrow(() -> new RuntimeException("Idea not found"));
        User expert = userService.getUserByUsername(expertUsername)
                .orElseThrow(() -> new RuntimeException("Expert not found"));

        // Prevent multiple evaluations by same expert
        repository.findByIdeaAndExpert(idea, expert).ifPresent(e -> {
            throw new RuntimeException("You have already evaluated this idea");
        });

        ExpertEvaluation ev = new ExpertEvaluation();
        ev.setIdea(idea);
        ev.setExpert(expert);
        ev.setNovelty(dto.getNovelty());
        ev.setSocietalImpact(dto.getSocietalImpact());
        ev.setMarketPotential(dto.getMarketPotential());
        ev.setFeasibility(dto.getFeasibility());
        ev.setScalability(dto.getScalability());

        double avg = (ev.getNovelty() + ev.getSocietalImpact() + ev.getMarketPotential() + ev.getFeasibility()
                + ev.getScalability()) / 5.0;
        ev.setAverageScore(avg);

        return repository.save(ev);
    }

    @Transactional(readOnly = true)
    public List<ExpertEvaluation> getByIdea(Long ideaId) {
        Idea idea = ideaRepository.findById(ideaId).orElseThrow(() -> new RuntimeException("Idea not found"));
        return repository.findByIdea(idea);
    }
}
