package com.resolvenow.complaint.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resolvenow.complaint.dto.ComplaintRequest;
import com.resolvenow.complaint.dto.ComplaintResponse;
import com.resolvenow.complaint.entity.ComplaintCategory;
import com.resolvenow.complaint.entity.ComplaintPriority;
import com.resolvenow.complaint.entity.ComplaintStatus;
import com.resolvenow.complaint.service.ComplaintService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ComplaintController.class)
class ComplaintControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ComplaintService complaintService;

    @Test
    void createComplaint_validRequest_returns201() throws Exception {
        ComplaintRequest request = new ComplaintRequest(
                "Billing error",
                "Charged twice for subscription",
                ComplaintCategory.BILLING,
                ComplaintPriority.MEDIUM
        );
        ComplaintResponse response = ComplaintResponse.builder()
                .id(1L)
                .ticketNumber("RN-2026-XYZ123")
                .title("Billing error")
                .status(ComplaintStatus.OPEN)
                .customerId(5L)
                .customerName("alice")
                .build();

        when(complaintService.createComplaint(any(), eq(5L), eq("alice"), eq("Bearer token")))
                .thenReturn(response);

        mockMvc.perform(post("/api/complaints")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("userId", "5")
                        .header("loggedInUser", "alice")
                        .header("Authorization", "Bearer token")
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.ticketNumber").value("RN-2026-XYZ123"));
    }

    @Test
    void createComplaint_blankTitle_returns400() throws Exception {
        ComplaintRequest invalid = new ComplaintRequest(
                "",
                "Missing title",
                ComplaintCategory.BILLING,
                ComplaintPriority.LOW
        );

        mockMvc.perform(post("/api/complaints")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("userId", "5")
                        .header("loggedInUser", "alice")
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllComplaints_asCustomer_filtersByCustomerId() throws Exception {
        when(complaintService.getComplaintsByCustomer(5L)).thenReturn(List.of());

        mockMvc.perform(get("/api/complaints")
                        .header("userRole", "CUSTOMER")
                        .header("userId", "5"))
                .andExpect(status().isOk());

        verify(complaintService).getComplaintsByCustomer(5L);
    }

    @Test
    void resolveComplaint_asCustomer_returns403() throws Exception {
        mockMvc.perform(patch("/api/complaints/1/resolve")
                        .header("userRole", "CUSTOMER"))
                .andExpect(status().isForbidden());
    }

    @Test
    void resolveComplaint_asAgent_returns200() throws Exception {
        ComplaintResponse resolved = ComplaintResponse.builder()
                .id(1L)
                .status(ComplaintStatus.RESOLVED)
                .build();
        when(complaintService.resolveComplaint(1L)).thenReturn(resolved);

        mockMvc.perform(patch("/api/complaints/1/resolve")
                        .header("userRole", "AGENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"));
    }

    @Test
    void deleteComplaint_asAgent_returns403() throws Exception {
        mockMvc.perform(delete("/api/complaints/1")
                        .header("userRole", "AGENT"))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteComplaint_asAdmin_returns200() throws Exception {
        mockMvc.perform(delete("/api/complaints/1")
                        .header("userRole", "ADMIN"))
                .andExpect(status().isOk());

        verify(complaintService).deleteComplaint(1L);
    }
}
