package com.resolvenow.notification.service;

import com.resolvenow.notification.dto.NotificationRequest;
import com.resolvenow.notification.entity.Notification;
import com.resolvenow.notification.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void createNotification_savesNotificationEntity() {
        NotificationRequest req = NotificationRequest.builder()
                .userId(5L)
                .complaintId(10L)
                .title("Complaint Assigned")
                .message("Assigned to TECHNICAL_SUPPORT")
                .type("COMPLAINT_ASSIGNED")
                .build();

        notificationService.createNotification(req);

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(captor.capture());
        assertThat(captor.getValue().getUserId()).isEqualTo(5L);
        assertThat(captor.getValue().getComplaintId()).isEqualTo(10L);
        assertThat(captor.getValue().getTitle()).isEqualTo("Complaint Assigned");
    }

    @Test
    void getUserNotifications_forNonAdmin_mergesSystemNotifications() {
        Notification userNotif = Notification.builder().id(1L).userId(5L).title("User").build();
        Notification sysNotif = Notification.builder().id(2L).userId(0L).title("System").build();

        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(5L))
                .thenReturn(new ArrayList<>(List.of(userNotif)));
        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(0L))
                .thenReturn(List.of(sysNotif));

        List<Notification> result = notificationService.getUserNotifications(5L);

        assertThat(result).hasSize(2);
    }

    @Test
    void getUserNotifications_forSystemUserZero_doesNotQueryTwice() {
        Notification sysNotif = Notification.builder().id(2L).userId(0L).title("System").build();
        when(notificationRepository.findByUserIdOrderByCreatedAtDesc(0L))
                .thenReturn(new ArrayList<>(List.of(sysNotif)));

        List<Notification> result = notificationService.getUserNotifications(0L);

        assertThat(result).hasSize(1);
        verify(notificationRepository, times(1)).findByUserIdOrderByCreatedAtDesc(0L);
    }

    @Test
    void markAsRead_whenFound_setsReadTrueAndSaves() {
        Notification notif = Notification.builder().id(1L).userId(5L).isRead(false).build();
        when(notificationRepository.findById(1L)).thenReturn(Optional.of(notif));

        notificationService.markAsRead(1L);

        assertThat(notif.isRead()).isTrue();
        verify(notificationRepository).save(notif);
    }

    @Test
    void markAllAsRead_marksAllUnreadAndSavesAll() {
        Notification n1 = Notification.builder().id(1L).userId(5L).isRead(false).build();
        Notification n2 = Notification.builder().id(2L).userId(5L).isRead(false).build();
        when(notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(5L))
                .thenReturn(List.of(n1, n2));

        notificationService.markAllAsRead(5L);

        assertThat(n1.isRead()).isTrue();
        assertThat(n2.isRead()).isTrue();
        verify(notificationRepository).saveAll(List.of(n1, n2));
    }
}
