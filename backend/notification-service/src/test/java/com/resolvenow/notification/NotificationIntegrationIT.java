package com.resolvenow.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolvenow.notification.dto.NotificationRequest;
import com.resolvenow.notification.entity.Notification;
import com.resolvenow.notification.repository.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificationIntegrationIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private NotificationRepository notificationRepository;

    @BeforeEach
    void cleanDb() {
        notificationRepository.deleteAll();
    }

    @Test
    void createFetchAndMarkRead_persistsInH2() throws Exception {
        NotificationRequest req = NotificationRequest.builder()
                .userId(15L)
                .complaintId(88L)
                .title("Ticket Updated")
                .message("Agent assigned")
                .type("ASSIGNED")
                .build();

        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());

        List<Notification> saved = notificationRepository.findByUserIdOrderByCreatedAtDesc(15L);
        assertThat(saved).hasSize(1);
        assertThat(saved.get(0).isRead()).isFalse();

        mockMvc.perform(get("/api/notifications/unread")
                        .header("userId", "15")
                        .header("userRole", "CUSTOMER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(put("/api/notifications/" + saved.get(0).getId() + "/read"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/notifications/unread")
                        .header("userId", "15")
                        .header("userRole", "CUSTOMER"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }
}
