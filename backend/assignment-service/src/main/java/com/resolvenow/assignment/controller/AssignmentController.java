package com.resolvenow.assignment.controller;

import com.resolvenow.assignment.dto.AssignmentRequest;
import com.resolvenow.assignment.entity.Assignment;
import com.resolvenow.assignment.service.AssignmentService;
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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
@Tag(name = "Assignments", description = "Endpoints for assigning complaints to agents and retrieving assignment records")
@SecurityRequirement(name = "bearerAuth")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @Operation(
        summary = "Assign a complaint to an agent",
        description = "Creates a new assignment record linking a complaint to an agent. Typically called by ADMIN."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Assignment created successfully",
                content = @Content(schema = @Schema(implementation = Assignment.class))),
        @ApiResponse(responseCode = "400", description = "Invalid assignment data", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @PostMapping
    public ResponseEntity<Assignment> assignComplaint(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "Assignment request containing complaint ID and agent ID", required = true,
                content = @Content(schema = @Schema(implementation = AssignmentRequest.class))
            )
            @RequestBody AssignmentRequest request,
            HttpServletRequest httpRequest) {
        String token = httpRequest.getHeader("Authorization");
        return ResponseEntity.ok(assignmentService.assignComplaint(request, token));
    }

    @Operation(summary = "Get all assignments", description = "Returns all assignment records in the system.")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of all assignments",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = Assignment.class)))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping
    public ResponseEntity<List<Assignment>> getAllAssignments() {
        return ResponseEntity.ok(assignmentService.getAllAssignments());
    }

    @Operation(
        summary = "Get assignment by complaint ID",
        description = "Returns the assignment record for a specific complaint, if one exists."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Assignment found",
                content = @Content(schema = @Schema(implementation = Assignment.class))),
        @ApiResponse(responseCode = "404", description = "No assignment found for this complaint", content = @Content),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<Assignment> getAssignmentByComplaintId(
            @Parameter(description = "ID of the complaint", required = true, example = "1")
            @PathVariable Long complaintId) {
        return assignmentService.getAssignmentByComplaintId(complaintId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Get assignments for the logged-in agent",
        description = "Returns all complaints assigned to the agent making the request. Requires AGENT role."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of assignments for the agent",
                content = @Content(array = @ArraySchema(schema = @Schema(implementation = Assignment.class)))),
        @ApiResponse(responseCode = "401", description = "Unauthorized", content = @Content)
    })
    @GetMapping("/agent")
    public ResponseEntity<List<Assignment>> getAssignmentsByAgent(
            @Parameter(description = "ID of the agent (injected by gateway)", required = true, example = "5")
            @RequestHeader("userId") Long agentId) {
        return ResponseEntity.ok(assignmentService.getAssignmentsByAgentId(agentId));
    }
}
