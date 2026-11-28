package com.resolvenow.notification.dto;

public class NotificationRequest {
    private Long userId;
    private Long complaintId;
    private String title;
    private String message;
    private String type;

    public NotificationRequest() {
    }

    public NotificationRequest(Long userId, Long complaintId, String title, String message, String type) {
        this.userId = userId;
        this.complaintId = complaintId;
        this.title = title;
        this.message = message;
        this.type = type;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(Long complaintId) {
        this.complaintId = complaintId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public static NotificationRequestBuilder builder() {
        return new NotificationRequestBuilder();
    }

    public static class NotificationRequestBuilder {
        private Long userId;
        private Long complaintId;
        private String title;
        private String message;
        private String type;

        public NotificationRequestBuilder userId(Long userId) {
            this.userId = userId;
            return this;
        }

        public NotificationRequestBuilder complaintId(Long complaintId) {
            this.complaintId = complaintId;
            return this;
        }

        public NotificationRequestBuilder title(String title) {
            this.title = title;
            return this;
        }

        public NotificationRequestBuilder message(String message) {
            this.message = message;
            return this;
        }

        public NotificationRequestBuilder type(String type) {
            this.type = type;
            return this;
        }

        public NotificationRequest build() {
            return new NotificationRequest(userId, complaintId, title, message, type);
        }
    }
}
