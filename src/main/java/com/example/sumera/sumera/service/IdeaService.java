package com.example.sumera.sumera.service;

import com.example.sumera.sumera.entity.Idea;
import com.example.sumera.sumera.repository.IdeaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdeaService {

    private final IdeaRepository ideaRepository;

    public Idea createIdea(Idea idea) {
        return ideaRepository.save(idea);
    }

    public Optional<Idea> getIdeaById(Long id) {
        return ideaRepository.findById(id);
    }

    public Idea updateIdea(Idea idea) {
        return ideaRepository.save(idea);
    }

    public void deleteIdea(Long id) {
        ideaRepository.deleteById(id);
    }

    public List<Idea> getIdeasByOwner(Long userId) {
        return ideaRepository.findByOwnerUserId(userId);
    }

    public List<Idea> getAllIdeas() {
        return ideaRepository.findAll();
    }

    public List<Idea> getIdeasByConfidentialityLevel(Idea.ConfidentialityLevel level) {
        return ideaRepository.findByConfidentialityLevel(level);
    }

    public List<Idea> getIdeasByStage(String stage) {
        return ideaRepository.findByStage(stage);
    }

    public List<Idea> getIdeasByTargetMarket(String market) {
        return ideaRepository.findByTargetMarketContaining(market);
    }

    public List<Idea> getPublicIdeas() {
        return ideaRepository.findByConfidentialityLevel(Idea.ConfidentialityLevel.PUBLIC);
    }

    public List<Idea> getIdeasForInvestors() {
        return ideaRepository.findByConfidentialityLevelIn(
                List.of(Idea.ConfidentialityLevel.PUBLIC, Idea.ConfidentialityLevel.INVESTOR_ACCESSIBLE));
    }

    public Idea shareIdea(Long ideaId, Idea.ConfidentialityLevel newLevel) {
        Optional<Idea> ideaOpt = ideaRepository.findById(ideaId);
        if (ideaOpt.isPresent()) {
            Idea idea = ideaOpt.get();
            idea.setConfidentialityLevel(newLevel);
            return ideaRepository.save(idea);
        }
        return null;
    }
}
