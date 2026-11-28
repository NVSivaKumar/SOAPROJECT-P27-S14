package com.resolvenow.complaint.dto;

import com.resolvenow.complaint.entity.ComplaintCategory;
import com.resolvenow.complaint.entity.ComplaintPriority;
import com.resolvenow.complaint.entity.ComplaintStatus;

import java.time.LocalDateTime;

public class ComplaintResponse {
    private Long id;
    private String ticketNumber;
    private String title;
    private String description;
    private ComplaintCategory category;
    private ComplaintPriority priority;
    private ComplaintStatus status;
    private Long customerId;
    private String customerName;
    private String assignedDepartment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;

    public ComplaintResponse() {
    }

    public ComplaintResponse(Long id, String ticketNumber, String title, String description,
                             ComplaintCategory category, ComplaintPriority priority, ComplaintStatus status,
                             Long customerId, String customerName, String assignedDepartment,
                             LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime resolvedAt) {
        this.id = id;
        this.ticketNumber = ticketNumber;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = status;
        this.customerId = customerId;
        this.customerName = customerName;
        this.assignedDepartment = assignedDepartment;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.resolvedAt = resolvedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public void setTicketNumber(String ticketNumber) {
        this.ticketNumber = ticketNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ComplaintCategory getCategory() {
        return category;
    }

    public void setCategory(ComplaintCategory category) {
        this.category = category;
    }

    public ComplaintPriority getPriority() {
        return priority;
    }

    public void setPriority(ComplaintPriority priority) {
        this.priority = priority;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void setStatus(ComplaintStatus status) {
        this.status = status;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getAssignedDepartment() {
        return assignedDepartment;
    }

    public void setAssignedDepartment(String assignedDepartment) {
        this.assignedDepartment = assignedDepartment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public LocalDateTime getResolvedAt() {
        return resolvedAt;
    }

    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }

    public static ComplaintResponseBuilder builder() {
        return new ComplaintResponseBuilder();
    }

    public static class ComplaintResponseBuilder {
        private Long id;
        private String ticketNumber;
        private String title;
        private String description;
        private ComplaintCategory category;
        private ComplaintPriority priority;
        private ComplaintStatus status;
        private Long customerId;
        private String customerName;
        private String assignedDepartment;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime resolvedAt;

        public ComplaintResponseBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public ComplaintResponseBuilder ticketNumber(String ticketNumber) {
            this.ticketNumber = ticketNumber;
            return this;
        }

        public ComplaintResponseBuilder title(String title) {
            this.title = title;
            return this;
        }

        public ComplaintResponseBuilder description(String description) {
            this.description = description;
            return this;
        }

        public ComplaintResponseBuilder category(ComplaintCategory category) {
            this.category = category;
            return this;
        }

        public ComplaintResponseBuilder priority(ComplaintPriority priority) {
            this.priority = priority;
            return this;
        }

        public ComplaintResponseBuilder status(ComplaintStatus status) {
            this.status = status;
            return this;
        }

        public ComplaintResponseBuilder customerId(Long customerId) {
            this.customerId = customerId;
            return this;
        }

        public ComplaintResponseBuilder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public ComplaintResponseBuilder assignedDepartment(String assignedDepartment) {
            this.assignedDepartment = assignedDepartment;
            return this;
        }

        public ComplaintResponseBuilder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public ComplaintResponseBuilder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public ComplaintResponseBuilder resolvedAt(LocalDateTime resolvedAt) {
            this.resolvedAt = resolvedAt;
            return this;
        }

        public ComplaintResponse build() {
            return new ComplaintResponse(id, ticketNumber, title, description, category, priority, status,
                    customerId, customerName, assignedDepartment, createdAt, updatedAt, resolvedAt);
        }
    }
}
