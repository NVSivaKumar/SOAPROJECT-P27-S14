package com.resolvenow.complaint.service;

import com.resolvenow.complaint.client.AssignmentClient;
import com.resolvenow.complaint.dto.AssignmentRequest;
import com.resolvenow.complaint.dto.ComplaintRequest;
import com.resolvenow.complaint.dto.ComplaintResponse;
import com.resolvenow.complaint.entity.Complaint;
import com.resolvenow.complaint.entity.ComplaintStatus;
import com.resolvenow.complaint.repository.ComplaintRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
@SuppressWarnings("null")
public class ComplaintService {

    private static final Logger log = LoggerFactory.getLogger(ComplaintService.class);

    private final ComplaintRepository complaintRepository;
    private final AssignmentClient assignmentClient;

    public ComplaintService(ComplaintRepository complaintRepository, AssignmentClient assignmentClient) {
        this.complaintRepository = complaintRepository;
        this.assignmentClient = assignmentClient;
    }

    public ComplaintResponse createComplaint(ComplaintRequest request, Long customerId, String customerName, String token) {
        String ticketNumber = "RN-" + Year.now().getValue() + "-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        Complaint complaint = Complaint.builder()
                .ticketNumber(ticketNumber)
                .title(request.getTitle())
                .description(request.getDescription())
                .category(request.getCategory())
                .priority(request.getPriority())
                .status(ComplaintStatus.OPEN)
                .customerId(customerId)
                .customerName(customerName)
                .build();

        complaint = complaintRepository.save(complaint);

        try {
            AssignmentRequest assignmentRequest = AssignmentRequest.builder()
                    .complaintId(complaint.getId())
                    .category(complaint.getCategory().name())
                    .build();
            assignmentClient.assignComplaint(assignmentRequest, token);
        } catch (Exception e) {
            log.error("Failed to assign complaint to a department", e);
        }

        return mapToResponse(complaint);
    }

    public List<ComplaintResponse> getAllComplaints() {
        return complaintRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ComplaintResponse> getComplaintsByCustomer(Long customerId) {
        return complaintRepository.findByCustomerId(customerId).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ComplaintResponse getComplaintById(Long id) {
        return mapToResponse(getOrThrow(id));
    }

    public ComplaintResponse resolveComplaint(Long id) {
        Complaint complaint = getOrThrow(id);
        complaint.setStatus(ComplaintStatus.RESOLVED);
        complaint.setResolvedAt(LocalDateTime.now());
        return mapToResponse(complaintRepository.save(complaint));
    }

    public void deleteComplaint(Long id) {
        if (!complaintRepository.existsById(id)) {
            throw new RuntimeException("Complaint not found");
        }
        complaintRepository.deleteById(id);
    }

    // ── shared: fetch complaint or throw if missing ──
    private Complaint getOrThrow(Long id) {
        return complaintRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Complaint not found"));
    }

    private ComplaintResponse mapToResponse(Complaint complaint) {
        return ComplaintResponse.builder()
                .id(complaint.getId())
                .ticketNumber(complaint.getTicketNumber())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .category(complaint.getCategory())
                .priority(complaint.getPriority())
                .status(complaint.getStatus())
                .customerId(complaint.getCustomerId())
                .customerName(complaint.getCustomerName())
                .assignedDepartment(complaint.getAssignedDepartment())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .resolvedAt(complaint.getResolvedAt())
                .build();
    }
}

