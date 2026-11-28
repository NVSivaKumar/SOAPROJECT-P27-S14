package com.resolvenow.complaint;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolvenow.complaint.client.AssignmentClient;
import com.resolvenow.complaint.dto.ComplaintRequest;
import com.resolvenow.complaint.entity.ComplaintCategory;
import com.resolvenow.complaint.entity.ComplaintPriority;
import com.resolvenow.complaint.repository.ComplaintRepository;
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
class ComplaintIntegrationIT {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ComplaintRepository complaintRepository;

    @MockBean
    private AssignmentClient assignmentClient;

    @BeforeEach
    void cleanDb() {
        complaintRepository.deleteAll();
    }

    @Test
    void fullComplaintLifecycle_createFetchResolveDelete() throws Exception {
        ComplaintRequest request = new ComplaintRequest(
                "Slow network",
                "Latency spikes every evening",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH
        );

        // Create complaint
        String createBody = mockMvc.perform(post("/api/complaints")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("userId", "42")
                        .header("loggedInUser", "bob")
                        .header("Authorization", "Bearer test-jwt")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.customerId").value(42))
                .andReturn().getResponse().getContentAsString();

        Long createdId = objectMapper.readTree(createBody).get("id").asLong();
        verify(assignmentClient).assignComplaint(any(), any());
        assertThat(complaintRepository.findByCustomerId(42L)).hasSize(1);

        // Fetch as customer
        mockMvc.perform(get("/api/complaints")
                        .header("userRole", "CUSTOMER")
                        .header("userId", "42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        // Resolve as agent
        mockMvc.perform(patch("/api/complaints/" + createdId + "/resolve")
                        .header("userRole", "AGENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolvedAt").isNotEmpty());

        // Delete as admin
        mockMvc.perform(delete("/api/complaints/" + createdId)
                        .header("userRole", "ADMIN"))
                .andExpect(status().isOk());

        assertThat(complaintRepository.findById(createdId)).isEmpty();
    }
}
