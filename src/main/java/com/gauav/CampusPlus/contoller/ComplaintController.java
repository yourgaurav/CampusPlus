package com.gauav.CampusPlus.contoller;


import com.gauav.CampusPlus.Service.ComplaintService;
import com.gauav.CampusPlus.dto.ComplaintRequest;
import com.gauav.CampusPlus.dto.ComplaintResponse;
import com.gauav.CampusPlus.entity.ComplaintCategory;
import com.gauav.CampusPlus.entity.ComplaintPriority;
import com.gauav.CampusPlus.entity.ComplaintStatus;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/complaints")
public class ComplaintController {
    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    public ResponseEntity<ComplaintResponse> createComplaint( @Valid @RequestBody ComplaintRequest complaintRequest,@RequestParam Long studentId) {
        ComplaintResponse complaintResponse = complaintService.createComplaint(complaintRequest, studentId);

        return ResponseEntity.status(HttpStatus.CREATED).body(complaintResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponse> getComplaint(@PathVariable("id") Long complaintId) {

        ComplaintResponse response = complaintService.getComplaintById(complaintId);
        return ResponseEntity.ok(response);
    }



    @GetMapping
    public ResponseEntity<Page<ComplaintResponse>> getComplaints(
            @RequestParam(required = false) ComplaintStatus status,
            @RequestParam(required = false)ComplaintCategory category,
            @RequestParam(required = false) ComplaintPriority priority,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) Long assignedToId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction
            ) {
        Page<ComplaintResponse> complaints =
                complaintService.filterComplaints(
                        status,
                        category,
                        priority,
                        departmentId,
                        studentId,
                        assignedToId,
                        page,
                        size,
                        sortBy,
                        direction
                );

        return ResponseEntity.ok(complaints);
    }

    @PutMapping("/{complaintId}/assign")
    public ResponseEntity<ComplaintResponse> assignComplaint(@PathVariable("complaintId") Long complaintId , @RequestParam Long staffId) {
        ComplaintResponse response = complaintService.assignComplaint(complaintId, staffId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{complaintId}/status")
    public ResponseEntity<ComplaintResponse> updateComplaintStatus(
            @PathVariable Long complaintId,
            @RequestParam ComplaintStatus status
    ){
        ComplaintResponse response =
                     complaintService.updateComplaintStatus(
                         complaintId, status);

        return ResponseEntity.ok(response);
    }
}
