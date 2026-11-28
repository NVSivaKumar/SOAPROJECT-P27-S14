package com.resolvenow.assignment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolvenow.assignment.client.NotificationClient;
import com.resolvenow.assignment.dto.AssignmentRequest;
import com.resolvenow.assignment.repository.AssignmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AssignmentIntegrationIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @MockBean
    private NotificationClient notificationClient;

    @BeforeEach
    void cleanDb() {
        assignmentRepository.deleteAll();
    }

    @Test
    void assignAndQueryByComplaintId_persistsInH2AndNotifies() throws Exception {
        AssignmentRequest request = new AssignmentRequest(77L, "BILLING");

        mockMvc.perform(post("/api/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer test-jwt")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.complaintId").value(77))
                .andExpect(jsonPath("$.department").value("BILLING"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        verify(notificationClient).sendNotification(any(), any());
        assertThat(assignmentRepository.findByComplaintId(77L)).isPresent();

        mockMvc.perform(get("/api/assignments/complaint/77"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("BILLING"));

        mockMvc.perform(get("/api/assignments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }
}
