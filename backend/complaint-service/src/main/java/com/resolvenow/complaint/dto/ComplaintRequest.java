package com.resolvenow.complaint.dto;

import com.resolvenow.complaint.entity.ComplaintCategory;
import com.resolvenow.complaint.entity.ComplaintPriority;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Request body for submitting a new complaint")
public class ComplaintRequest {
    @Schema(description = "Short title of the complaint", example = "Internet not working", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Title is required")
    private String title;

    @Schema(description = "Detailed description of the issue", example = "My internet connection has been down for 2 days.", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "Description is required")
    private String description;

    @Schema(description = "Category of the complaint", example = "TECHNICAL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Category is required")
    private ComplaintCategory category;

    @Schema(description = "Priority level of the complaint", example = "HIGH", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "Priority is required")
    private ComplaintPriority priority;

    public ComplaintRequest() {
    }

    public ComplaintRequest(String title, String description, ComplaintCategory category, ComplaintPriority priority) {
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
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
}
