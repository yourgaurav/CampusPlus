package com.gauav.CampusPlus.contoller;


import com.gauav.CampusPlus.Service.ComplaintService;
import com.gauav.CampusPlus.dto.ComplaintRequest;
import com.gauav.CampusPlus.dto.ComplaintResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<List<ComplaintResponse>> getAllComplaints() {
        List<ComplaintResponse> response = complaintService.getAllComplaints();
        return ResponseEntity.ok(response);

    }
}
