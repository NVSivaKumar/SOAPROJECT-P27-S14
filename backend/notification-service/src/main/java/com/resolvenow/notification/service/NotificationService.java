package com.resolvenow.notification.service;

import com.resolvenow.notification.dto.NotificationRequest;
import com.resolvenow.notification.entity.Notification;
import com.resolvenow.notification.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @SuppressWarnings("null")
    public void createNotification(NotificationRequest request) {
        Notification notification = Notification.builder()
                .userId(request.getUserId())
                .complaintId(request.getComplaintId())
                .title(request.getTitle())
                .message(request.getMessage())
                .type(request.getType())
                .build();
        
        notificationRepository.save(notification);
    }

    public List<Notification> getUserNotifications(Long userId) {
        List<Notification> userNotifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        if (userId != 0L) {
            List<Notification> systemNotifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(0L);
            userNotifications.addAll(systemNotifications);
        }
        return userNotifications;
    }

    public List<Notification> getUnreadNotifications(Long userId) {
        return notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
    }

    @SuppressWarnings("null")
    public void markAsRead(Long id) {
        notificationRepository.findById(id).ifPresent(notification -> {
            notification.setRead(true);
            notificationRepository.save(notification);
        });
    }

    public void markAllAsRead(Long userId) {
        List<Notification> unread = notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        unread.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(unread);
    }
}
