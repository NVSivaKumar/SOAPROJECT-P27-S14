package com.resolvenow.assignment.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request body for assigning a complaint to an agent")
public class AssignmentRequest {
    @Schema(description = "ID of the complaint to assign", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long complaintId;

    @Schema(description = "Category of the complaint (used for matching agents)", example = "TECHNICAL", requiredMode = Schema.RequiredMode.REQUIRED)
    private String category;

    public AssignmentRequest() {
    }

    public AssignmentRequest(Long complaintId, String category) {
        this.complaintId = complaintId;
        this.category = category;
    }

    public Long getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(Long complaintId) {
        this.complaintId = complaintId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public static AssignmentRequestBuilder builder() {
        return new AssignmentRequestBuilder();
    }

    public static class AssignmentRequestBuilder {
        private Long complaintId;
        private String category;

        public AssignmentRequestBuilder complaintId(Long complaintId) {
            this.complaintId = complaintId;
            return this;
        }

        public AssignmentRequestBuilder category(String category) {
            this.category = category;
            return this;
        }

        public AssignmentRequest build() {
            return new AssignmentRequest(complaintId, category);
        }
    }
}
