package com.resolvenow.assignment.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolvenow.assignment.dto.AssignmentRequest;
import com.resolvenow.assignment.entity.Assignment;
import com.resolvenow.assignment.entity.AssignmentStatus;
import com.resolvenow.assignment.service.AssignmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AssignmentController.class)
class AssignmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AssignmentService assignmentService;

    @Test
    void assignComplaint_returns200WithAssignment() throws Exception {
        AssignmentRequest req = new AssignmentRequest(10L, "TECHNICAL");
        Assignment saved = Assignment.builder()
                .id(1L)
                .complaintId(10L)
                .department("TECHNICAL_SUPPORT")
                .status(AssignmentStatus.PENDING)
                .build();

        when(assignmentService.assignComplaint(any(), eq("Bearer jwt"))).thenReturn(saved);

        mockMvc.perform(post("/api/assignments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer jwt")
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("TECHNICAL_SUPPORT"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void getAssignmentByComplaintId_whenMissing_returns404() throws Exception {
        when(assignmentService.getAssignmentByComplaintId(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/assignments/complaint/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAssignmentsByAgent_returnsAgentAssignments() throws Exception {
        Assignment a = Assignment.builder().id(1L).complaintId(10L).assignedAgentId(5L).build();
        when(assignmentService.getAssignmentsByAgentId(5L)).thenReturn(List.of(a));

        mockMvc.perform(get("/api/assignments/agent")
                        .header("userId", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].assignedAgentId").value(5));
    }
}
