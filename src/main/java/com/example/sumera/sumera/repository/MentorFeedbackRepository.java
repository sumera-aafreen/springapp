package com.example.sumera.sumera.repository;

import com.example.sumera.sumera.entity.MentorFeedback;
import com.example.sumera.sumera.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MentorFeedbackRepository extends JpaRepository<MentorFeedback, Long> {
    
    List<MentorFeedback> findByMentor(User mentor);
    
    List<MentorFeedback> findByMentorUserId(Long mentorId);
    
    List<MentorFeedback> findByIdeaIdeaId(Long ideaId);
    
    List<MentorFeedback> findByFeedbackType(String feedbackType);
    
    @Query("SELECT mf FROM MentorFeedback mf WHERE mf.rating >= :minRating")
    List<MentorFeedback> findByRatingGreaterThanEqual(@Param("minRating") Integer minRating);
    
    @Query("SELECT mf FROM MentorFeedback mf WHERE mf.idea.owner.userId = :userId")
    List<MentorFeedback> findByIdeaOwnerUserId(@Param("userId") Long userId);
}
