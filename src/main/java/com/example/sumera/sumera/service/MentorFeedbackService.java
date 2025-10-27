package com.example.sumera.sumera.service;

import com.example.sumera.sumera.entity.MentorFeedback;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.entity.Idea;
import com.example.sumera.sumera.repository.MentorFeedbackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MentorFeedbackService {
    
    private final MentorFeedbackRepository mentorFeedbackRepository;
    private final UserService userService;
    private final IdeaService ideaService;
    
    public MentorFeedback createMentorFeedback(MentorFeedback mentorFeedback) {
        mentorFeedback.setSubmissionDate(LocalDateTime.now());
        return mentorFeedbackRepository.save(mentorFeedback);
    }
    
    public Optional<MentorFeedback> getMentorFeedbackById(Long feedbackId) {
        return mentorFeedbackRepository.findById(feedbackId);
    }
    
    public List<MentorFeedback> getAllMentorFeedbacks() {
        return mentorFeedbackRepository.findAll();
    }
    
    public List<MentorFeedback> getMentorFeedbacksByMentor(Long mentorId) {
        return mentorFeedbackRepository.findByMentorUserId(mentorId);
    }
    
    public List<MentorFeedback> getMentorFeedbacksByIdea(Long ideaId) {
        return mentorFeedbackRepository.findByIdeaIdeaId(ideaId);
    }
    
    public List<MentorFeedback> getMentorFeedbacksByIdeaOwner(Long userId) {
        return mentorFeedbackRepository.findByIdeaOwnerUserId(userId);
    }
    
    public List<MentorFeedback> getMentorFeedbacksByType(String feedbackType) {
        return mentorFeedbackRepository.findByFeedbackType(feedbackType);
    }
    
    public List<MentorFeedback> getHighRatedFeedbacks(Integer minRating) {
        return mentorFeedbackRepository.findByRatingGreaterThanEqual(minRating);
    }
    
    public MentorFeedback updateMentorFeedback(MentorFeedback mentorFeedback) {
        return mentorFeedbackRepository.save(mentorFeedback);
    }
    
    public void deleteMentorFeedback(Long feedbackId) {
        mentorFeedbackRepository.deleteById(feedbackId);
    }
    
    public MentorFeedback submitMentorFeedback(Long ideaId, Long mentorId, String feedbackType,
                                             Integer rating, String comments, String recommendations,
                                             String strengths, String weaknesses, String nextSteps) {
        Optional<Idea> ideaOpt = ideaService.getIdeaById(ideaId);
        Optional<User> mentorOpt = userService.getUserById(mentorId);
        
        if (ideaOpt.isPresent() && mentorOpt.isPresent()) {
            MentorFeedback feedback = new MentorFeedback();
            feedback.setIdea(ideaOpt.get());
            feedback.setMentor(mentorOpt.get());
            feedback.setFeedbackType(feedbackType);
            feedback.setRating(rating);
            feedback.setComments(comments);
            feedback.setRecommendations(recommendations);
            feedback.setStrengths(strengths);
            feedback.setWeaknesses(weaknesses);
            feedback.setNextSteps(nextSteps);
            
            return createMentorFeedback(feedback);
        }
        return null;
    }
}
