package com.resolvenow.assignment.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "assignments")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long complaintId;

    @Column(nullable = false)
    private String department;

    private Long assignedAgentId;

    private String assignedAgentName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;

    public Assignment() {
    }

    public Assignment(Long id, Long complaintId, String department, Long assignedAgentId, String assignedAgentName, AssignmentStatus status, LocalDateTime assignedAt) {
        this.id = id;
        this.complaintId = complaintId;
        this.department = department;
        this.assignedAgentId = assignedAgentId;
        this.assignedAgentName = assignedAgentName;
        this.status = status;
        this.assignedAt = assignedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (this.assignedAt == null && this.status != AssignmentStatus.PENDING) {
            this.assignedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(Long complaintId) {
        this.complaintId = complaintId;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Long getAssignedAgentId() {
        return assignedAgentId;
    }

    public void setAssignedAgentId(Long assignedAgentId) {
        this.assignedAgentId = assignedAgentId;
    }

    public String getAssignedAgentName() {
        return assignedAgentName;
    }

    public void setAssignedAgentName(String assignedAgentName) {
        this.assignedAgentName = assignedAgentName;
    }

    public AssignmentStatus getStatus() {
        return status;
    }

    public void setStatus(AssignmentStatus status) {
        this.status = status;
    }

    public LocalDateTime getAssignedAt() {
        return assignedAt;
    }

    public void setAssignedAt(LocalDateTime assignedAt) {
        this.assignedAt = assignedAt;
    }

    public static AssignmentBuilder builder() {
        return new AssignmentBuilder();
    }

    public static class AssignmentBuilder {
        private Long id;
        private Long complaintId;
        private String department;
        private Long assignedAgentId;
        private String assignedAgentName;
        private AssignmentStatus status;
        private LocalDateTime assignedAt;

        public AssignmentBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public AssignmentBuilder complaintId(Long complaintId) {
            this.complaintId = complaintId;
            return this;
        }

        public AssignmentBuilder department(String department) {
            this.department = department;
            return this;
        }

        public AssignmentBuilder assignedAgentId(Long assignedAgentId) {
            this.assignedAgentId = assignedAgentId;
            return this;
        }

        public AssignmentBuilder assignedAgentName(String assignedAgentName) {
            this.assignedAgentName = assignedAgentName;
            return this;
        }

        public AssignmentBuilder status(AssignmentStatus status) {
            this.status = status;
            return this;
        }

        public AssignmentBuilder assignedAt(LocalDateTime assignedAt) {
            this.assignedAt = assignedAt;
            return this;
        }

        public Assignment build() {
            return new Assignment(id, complaintId, department, assignedAgentId, assignedAgentName, status, assignedAt);
        }
    }
}
