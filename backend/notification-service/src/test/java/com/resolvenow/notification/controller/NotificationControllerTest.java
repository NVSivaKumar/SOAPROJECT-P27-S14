package com.resolvenow.notification.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolvenow.notification.dto.NotificationRequest;
import com.resolvenow.notification.entity.Notification;
import com.resolvenow.notification.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private NotificationService notificationService;

    @Test
    void createNotification_returns200() throws Exception {
        NotificationRequest req = NotificationRequest.builder()
                .userId(5L).complaintId(10L).title("Update").message("Resolved").type("RESOLVED").build();

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());

        verify(notificationService).createNotification(any(NotificationRequest.class));
    }

    @Test
    void getUserNotifications_asAdmin_fetchesUserIdZero() throws Exception {
        when(notificationService.getUserNotifications(0L))
                .thenReturn(List.of(Notification.builder().id(1L).userId(0L).title("Admin").build()));

        mockMvc.perform(get("/api/notifications")
                        .header("userId", "99")
                        .header("userRole", "ADMIN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(notificationService).getUserNotifications(0L);
    }

    @Test
    void getUnreadNotifications_asCustomer_fetchesOwnUserId() throws Exception {
        when(notificationService.getUnreadNotifications(5L)).thenReturn(List.of());

        mockMvc.perform(get("/api/notifications/unread")
                        .header("userId", "5")
                        .header("userRole", "CUSTOMER"))
                .andExpect(status().isOk());

        verify(notificationService).getUnreadNotifications(5L);
    }

    @Test
    void markAsRead_returns200() throws Exception {
        mockMvc.perform(put("/api/notifications/1/read"))
                .andExpect(status().isOk());

        verify(notificationService).markAsRead(1L);
    }

    @Test
    void markAllAsRead_asCustomer_marksOwnUserId() throws Exception {
        mockMvc.perform(put("/api/notifications/read-all")
                        .header("userId", "5")
                        .header("userRole", "CUSTOMER"))
                .andExpect(status().isOk());

        verify(notificationService).markAllAsRead(5L);
    }
}
