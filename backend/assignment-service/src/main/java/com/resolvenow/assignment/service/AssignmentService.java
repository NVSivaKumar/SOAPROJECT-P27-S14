package com.resolvenow.assignment.service;

import com.resolvenow.assignment.client.NotificationClient;
import com.resolvenow.assignment.dto.AssignmentRequest;
import com.resolvenow.assignment.dto.NotificationRequest;
import com.resolvenow.assignment.entity.Assignment;
import com.resolvenow.assignment.entity.AssignmentStatus;
import com.resolvenow.assignment.repository.AssignmentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AssignmentService {

    private static final Logger log = LoggerFactory.getLogger(AssignmentService.class);

    private final AssignmentRepository assignmentRepository;
    private final NotificationClient notificationClient;

    public AssignmentService(AssignmentRepository assignmentRepository, NotificationClient notificationClient) {
        this.assignmentRepository = assignmentRepository;
        this.notificationClient = notificationClient;
    }

    @SuppressWarnings("null")
    public Assignment assignComplaint(AssignmentRequest request, String token) {
        String department = mapCategoryToDepartment(request.getCategory());

        Assignment assignment = Assignment.builder()
                .complaintId(request.getComplaintId())
                .department(department)
                .status(AssignmentStatus.PENDING)
                .build();

        assignment = assignmentRepository.save(assignment);

        try {
            NotificationRequest notification = NotificationRequest.builder()
                    .userId(0L) 
                    .complaintId(assignment.getComplaintId())
                    .title("Complaint Assigned")
                    .message("Complaint has been assigned to " + department)
                    .type("COMPLAINT_ASSIGNED")
                    .build();

            notificationClient.sendNotification(notification, token);
        } catch (Exception e) {
            log.error("Failed to send notification for assignment", e);
        }

        return assignment;
    }

    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    public Optional<Assignment> getAssignmentByComplaintId(Long complaintId) {
        return assignmentRepository.findByComplaintId(complaintId);
    }
    
    public List<Assignment> getAssignmentsByAgentId(Long agentId) {
        return assignmentRepository.findByAssignedAgentId(agentId);
    }

    private String mapCategoryToDepartment(String category) {
        return switch (category.toUpperCase()) {
            case "TECHNICAL" -> "TECHNICAL_SUPPORT";
            case "BILLING" -> "BILLING";
            case "ACCOUNT" -> "ACCOUNT_SUPPORT";
            case "NETWORK" -> "NETWORK_OPERATIONS";
            case "SECURITY" -> "SECURITY";
            default -> "GENERAL_SUPPORT";
        };
    }
}
