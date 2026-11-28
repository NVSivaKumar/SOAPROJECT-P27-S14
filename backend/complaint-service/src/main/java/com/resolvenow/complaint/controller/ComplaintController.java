package com.resolvenow.complaint.controller;

import com.resolvenow.complaint.dto.ComplaintRequest;
import com.resolvenow.complaint.dto.ComplaintResponse;
import com.resolvenow.complaint.service.ComplaintService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/complaints")
@Tag(name = "Complaints", description = "Endpoints for creating, retrieving, resolving, and deleting complaints")
@SecurityRequirement(name = "bearerAuth")
public class ComplaintController {
    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @Operation(
        summary = "Submit a new complaint",
        description = "Creates a new complaint. Requires CUSTOMER role. The userId and customerName " +
                "are extracted from the request headers (set by the API Gateway)."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Complaint created successfully",
                content = @Content(schema = @Schema(implementation = ComplaintResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid complaint data", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PostMapping
    public ResponseEntity<ComplaintResponse> createComplaint(
            @Valid @RequestBody ComplaintRequest request,
            @Parameter(description = "ID of the logged-in user (injected by gateway)", required = true, example = "1")
            @RequestHeader("userId") Long userId,
            @Parameter(description = "Username of the logged-in customer (injected by gateway)", required = true, example = "john.doe")
            @RequestHeader("loggedInUser") String customerName,
            HttpServletRequest httpRequest) {

        String token = httpRequest.getHeader("Authorization");
        return new ResponseEntity<>(complaintService.createComplaint(request, userId, customerName, token), HttpStatus.CREATED);
    }

    @Operation(
        summary = "Get all complaints",
        description = "Returns all complaints. CUSTOMER role sees only their own complaints; AGENT/ADMIN see all."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of complaints",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = ComplaintResponse.class)))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<ComplaintResponse>> getAllComplaints(
            @Parameter(description = "Role of the logged-in user (injected by gateway)", required = true, example = "CUSTOMER")
            @RequestHeader("userRole") String role,
            @Parameter(description = "ID of the logged-in user (injected by gateway)", required = true, example = "1")
            @RequestHeader("userId") Long userId) {
        if ("CUSTOMER".equals(role)) {
            return ResponseEntity.ok(complaintService.getComplaintsByCustomer(userId));
        }
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }

    @Operation(summary = "Get complaint by ID", description = "Returns the details of a single complaint by its ID.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Complaint found",
                content = @Content(schema = @Schema(implementation = ComplaintResponse.class))),
        @ApiResponse(responseCode = "404", description = "Complaint not found", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getComplaintById(
            @Parameter(description = "ID of the complaint", required = true, example = "1")
            @PathVariable Long id) {
        return ResponseEntity.ok(complaintService.getComplaintById(id));
    }

    @Operation(
        summary = "Resolve a complaint",
        description = "Marks a complaint as resolved. Only AGENT or ADMIN roles are permitted."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Complaint resolved",
                content = @Content(schema = @Schema(implementation = ComplaintResponse.class))),
        @ApiResponse(responseCode = "403", description = "Forbidden – insufficient role", content = @Content),
        @ApiResponse(responseCode = "404", description = "Complaint not found", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PatchMapping("/{id}/resolve")
    public ResponseEntity<?> resolveComplaint(
            @Parameter(description = "ID of the complaint to resolve", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Role of the logged-in user (injected by gateway)", required = true, example = "AGENT")
            @RequestHeader("userRole") String role) {
        if (!"AGENT".equals(role) && !"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only agents or admins can resolve tickets");
        }
        return ResponseEntity.ok(complaintService.resolveComplaint(id));
    }

    @Operation(
        summary = "Delete a complaint",
        description = "Permanently deletes a complaint. Only ADMIN role is permitted."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Complaint deleted successfully", content = @Content),
        @ApiResponse(responseCode = "403", description = "Forbidden – only admins can delete", content = @Content),
        @ApiResponse(responseCode = "404", description = "Complaint not found", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteComplaint(
            @Parameter(description = "ID of the complaint to delete", required = true, example = "1")
            @PathVariable Long id,
            @Parameter(description = "Role of the logged-in user (injected by gateway)", required = true, example = "ADMIN")
            @RequestHeader("userRole") String role) {
        if (!"ADMIN".equals(role)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Only admins can delete tickets");
        }
        complaintService.deleteComplaint(id);
        return ResponseEntity.ok().build();
    }
}
