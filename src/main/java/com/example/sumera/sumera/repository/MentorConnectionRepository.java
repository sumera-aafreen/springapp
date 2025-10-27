package com.example.sumera.sumera.repository;

import com.example.sumera.sumera.entity.MentorConnection;
import com.example.sumera.sumera.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MentorConnectionRepository extends JpaRepository<MentorConnection, Long> {
    List<MentorConnection> findByMentor(User mentor);
    List<MentorConnection> findByIdeaOwnerUserId(Long ownerId);
    boolean existsByMentorUserIdAndIdeaIdeaId(Long mentorId, Long ideaId);
}
