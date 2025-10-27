package com.example.sumera.sumera.service;

import com.example.sumera.sumera.entity.*;
import com.example.sumera.sumera.repository.MentorConnectionRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class MentorConnectionService {

    private final MentorConnectionRepository connectionRepository;
    private final UserService userService;
    private final IdeaService ideaService;
    private final com.example.sumera.sumera.service.NotificationService notificationService;
    private static final Logger log = LoggerFactory.getLogger(MentorConnectionService.class);

    public MentorConnection sendRequest(Long mentorId, Long ideaId, String message) {
        if (connectionRepository.existsByMentorUserIdAndIdeaIdeaId(mentorId, ideaId)) {
            throw new IllegalStateException("Request already sent for this idea");
        }

        User mentor = userService.getUserById(mentorId).orElseThrow();
        Idea idea = ideaService.getIdeaById(ideaId).orElseThrow();

        MentorConnection connection = MentorConnection.builder()
                .mentor(mentor)
                .idea(idea)
                .message(message)
                .status(MentorConnection.ConnectionStatus.PENDING)
                .build();

        return connectionRepository.save(connection);
    }

    public List<MentorConnection> getMentorRequests(Long mentorId) {
        User mentor = userService.getUserById(mentorId).orElseThrow();
        return connectionRepository.findByMentor(mentor);
    }

    public List<MentorConnection> getRequestsForEntrepreneur(Long ownerId) {
        return connectionRepository.findByIdeaOwnerUserId(ownerId);
    }

    public Optional<MentorConnection> updateStatus(Long connectionId, MentorConnection.ConnectionStatus status,
            Long requesterId) {
        Optional<MentorConnection> connOpt = connectionRepository.findById(connectionId);
        if (connOpt.isEmpty())
            return Optional.empty();

        MentorConnection conn = connOpt.get();
        // Ensure the requester is the owner of the idea (entrepreneur)
        if (conn.getIdea() == null || conn.getIdea().getOwner() == null
                || !conn.getIdea().getOwner().getUserId().equals(requesterId)) {
            throw new SecurityException("Only the idea owner can update the mentor request status");
        }

        conn.setStatus(status);
        MentorConnection saved = connectionRepository.save(conn);

        // Notify mentor when accepted
        if (status == MentorConnection.ConnectionStatus.ACCEPTED) {
            String msg = String.format("Your mentorship request for idea '%s' was accepted.",
                    conn.getIdea() != null ? conn.getIdea().getTitle() : "your idea");
            try {
                notificationService.createNotification(conn.getMentor().getUserId(), msg);
            } catch (Exception ex) {
                // don't block the response if notification creation fails, but log it so we can
                // debug
                log.error("Failed to create notification for mentorId={} connectionId={}",
                        conn.getMentor() != null ? conn.getMentor().getUserId() : null,
                        conn.getConnectionId(), ex);
            }
        }

        return Optional.of(saved);
    }
}
