package com.example.sumera.sumera.service;

import com.example.sumera.sumera.entity.Notification;
import com.example.sumera.sumera.entity.User;
import com.example.sumera.sumera.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserService userService;
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public Notification createNotification(Long recipientId, String message) {
        User recipient = userService.getUserById(recipientId).orElseThrow();
        Notification n = Notification.builder()
                .recipient(recipient)
                .message(message)
                .read(false)
                .build();
        Notification saved = notificationRepository.save(n);
        log.info("Created notification id={} recipientId={} message={}", saved.getId(), recipientId, message);
        return saved;
    }

    public List<Notification> getNotificationsForUser(Long userId) {
        User recipient = userService.getUserById(userId).orElseThrow();
        var list = notificationRepository.findByRecipientOrderByCreatedAtDesc(recipient);
        log.info("Fetched {} notifications for userId={}", list.size(), userId);
        return list;
    }
}
