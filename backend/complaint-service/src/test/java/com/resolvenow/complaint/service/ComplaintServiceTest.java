package com.resolvenow.complaint.service;

import com.resolvenow.complaint.client.AssignmentClient;
import com.resolvenow.complaint.dto.AssignmentRequest;
import com.resolvenow.complaint.dto.ComplaintRequest;
import com.resolvenow.complaint.dto.ComplaintResponse;
import com.resolvenow.complaint.entity.Complaint;
import com.resolvenow.complaint.entity.ComplaintCategory;
import com.resolvenow.complaint.entity.ComplaintPriority;
import com.resolvenow.complaint.entity.ComplaintStatus;
import com.resolvenow.complaint.repository.ComplaintRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ComplaintServiceTest {

    @Mock
    private ComplaintRepository complaintRepository;

    @Mock
    private AssignmentClient assignmentClient;

    @InjectMocks
    private ComplaintService complaintService;

    private ComplaintRequest validRequest;
    private Complaint savedComplaint;

    @BeforeEach
    void setUp() {
        validRequest = new ComplaintRequest(
                "Internet down",
                "No connectivity since morning",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH
        );

        savedComplaint = Complaint.builder()
                .id(1L)
                .ticketNumber("RN-" + Year.now().getValue() + "-ABC123")
                .title("Internet down")
                .description("No connectivity since morning")
                .category(ComplaintCategory.TECHNICAL)
                .priority(ComplaintPriority.HIGH)
                .status(ComplaintStatus.OPEN)
                .customerId(10L)
                .customerName("john.doe")
                .build();
    }

    @Test
    void createComplaint_savesAndTriggersAssignment() {
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> {
            Complaint c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        ComplaintResponse response = complaintService.createComplaint(validRequest, 10L, "john.doe", "Bearer jwt");

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTicketNumber()).startsWith("RN-" + Year.now().getValue() + "-");
        assertThat(response.getStatus()).isEqualTo(ComplaintStatus.OPEN);
        assertThat(response.getCustomerId()).isEqualTo(10L);
        assertThat(response.getCustomerName()).isEqualTo("john.doe");

        ArgumentCaptor<AssignmentRequest> captor = ArgumentCaptor.forClass(AssignmentRequest.class);
        verify(assignmentClient).assignComplaint(captor.capture(), eq("Bearer jwt"));
        assertThat(captor.getValue().getComplaintId()).isEqualTo(1L);
        assertThat(captor.getValue().getCategory()).isEqualTo("TECHNICAL");
    }

    @Test
    void createComplaint_whenAssignmentFails_stillReturnsCreatedComplaint() {
        when(complaintRepository.save(any(Complaint.class))).thenReturn(savedComplaint);
        doThrow(new RuntimeException("Assignment service unavailable"))
                .when(assignmentClient).assignComplaint(any(), any());

        ComplaintResponse response = complaintService.createComplaint(validRequest, 10L, "john.doe", "Bearer jwt");

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getTitle()).isEqualTo("Internet down");
    }

    @Test
    void getAllComplaints_returnsMappedList() {
        when(complaintRepository.findAll()).thenReturn(List.of(savedComplaint));

        List<ComplaintResponse> results = complaintService.getAllComplaints();

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getTicketNumber()).isEqualTo(savedComplaint.getTicketNumber());
    }

    @Test
    void getComplaintsByCustomer_returnsCustomerComplaints() {
        when(complaintRepository.findByCustomerId(10L)).thenReturn(List.of(savedComplaint));

        List<ComplaintResponse> results = complaintService.getComplaintsByCustomer(10L);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getCustomerId()).isEqualTo(10L);
    }

    @Test
    void getComplaintById_whenMissing_throwsException() {
        when(complaintRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> complaintService.getComplaintById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Complaint not found");
    }

    @Test
    void resolveComplaint_setsStatusAndResolvedAt() {
        when(complaintRepository.findById(1L)).thenReturn(Optional.of(savedComplaint));
        when(complaintRepository.save(any(Complaint.class))).thenAnswer(inv -> inv.getArgument(0));

        ComplaintResponse response = complaintService.resolveComplaint(1L);

        assertThat(response.getStatus()).isEqualTo(ComplaintStatus.RESOLVED);
        assertThat(response.getResolvedAt()).isNotNull();
    }

    @Test
    void deleteComplaint_whenExists_deletesById() {
        when(complaintRepository.existsById(1L)).thenReturn(true);

        complaintService.deleteComplaint(1L);

        verify(complaintRepository).deleteById(1L);
    }

    @Test
    void deleteComplaint_whenMissing_throwsException() {
        when(complaintRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> complaintService.deleteComplaint(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Complaint not found");
        verify(complaintRepository, never()).deleteById(any());
    }
}
