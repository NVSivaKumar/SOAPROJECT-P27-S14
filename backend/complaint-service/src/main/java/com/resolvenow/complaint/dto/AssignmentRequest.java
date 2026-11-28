package com.resolvenow.complaint.dto;

public class AssignmentRequest {
    private Long complaintId;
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
