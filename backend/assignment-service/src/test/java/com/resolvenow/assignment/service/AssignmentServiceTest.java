package com.resolvenow.assignment.service;

import com.resolvenow.assignment.client.NotificationClient;
import com.resolvenow.assignment.dto.AssignmentRequest;
import com.resolvenow.assignment.dto.NotificationRequest;
import com.resolvenow.assignment.entity.Assignment;
import com.resolvenow.assignment.entity.AssignmentStatus;
import com.resolvenow.assignment.repository.AssignmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private NotificationClient notificationClient;

    @InjectMocks
    private AssignmentService assignmentService;

    @ParameterizedTest
    @CsvSource({
            "TECHNICAL, TECHNICAL_SUPPORT",
            "billing, BILLING",
            "ACCOUNT, ACCOUNT_SUPPORT",
            "NETWORK, NETWORK_OPERATIONS",
            "SECURITY, SECURITY",
            "OTHER, GENERAL_SUPPORT"
    })
    void assignComplaint_mapsCategoryToDepartmentAndNotifies(String category, String expectedDept) {
        AssignmentRequest request = new AssignmentRequest(101L, category);
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> {
            Assignment a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        Assignment result = assignmentService.assignComplaint(request, "Bearer jwt");

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getComplaintId()).isEqualTo(101L);
        assertThat(result.getDepartment()).isEqualTo(expectedDept);
        assertThat(result.getStatus()).isEqualTo(AssignmentStatus.PENDING);

        ArgumentCaptor<NotificationRequest> notifCaptor = ArgumentCaptor.forClass(NotificationRequest.class);
        verify(notificationClient).sendNotification(notifCaptor.capture(), eq("Bearer jwt"));
        assertThat(notifCaptor.getValue().getComplaintId()).isEqualTo(101L);
        assertThat(notifCaptor.getValue().getMessage()).contains(expectedDept);
    }

    @Test
    void assignComplaint_whenNotificationFails_stillReturnsAssignment() {
        AssignmentRequest request = new AssignmentRequest(102L, "TECHNICAL");
        when(assignmentRepository.save(any(Assignment.class))).thenAnswer(inv -> inv.getArgument(0));
        doThrow(new RuntimeException("Notification down"))
                .when(notificationClient).sendNotification(any(), any());

        Assignment result = assignmentService.assignComplaint(request, "Bearer jwt");

        assertThat(result.getComplaintId()).isEqualTo(102L);
        assertThat(result.getDepartment()).isEqualTo("TECHNICAL_SUPPORT");
    }

    @Test
    void getAssignmentByComplaintId_returnsOptional() {
        Assignment assignment = Assignment.builder().id(1L).complaintId(50L).department("BILLING").build();
        when(assignmentRepository.findByComplaintId(50L)).thenReturn(Optional.of(assignment));

        Optional<Assignment> found = assignmentService.getAssignmentByComplaintId(50L);

        assertThat(found).isPresent();
        assertThat(found.get().getDepartment()).isEqualTo("BILLING");
    }

    @Test
    void getAssignmentsByAgentId_returnsList() {
        Assignment assignment = Assignment.builder().id(2L).complaintId(51L).assignedAgentId(7L).build();
        when(assignmentRepository.findByAssignedAgentId(7L)).thenReturn(List.of(assignment));

        List<Assignment> results = assignmentService.getAssignmentsByAgentId(7L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getAssignedAgentId()).isEqualTo(7L);
    }
}
