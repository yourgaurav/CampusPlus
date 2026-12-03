package com.gauav.CampusPlus.dto;


import com.gauav.CampusPlus.entity.ComplaintCategory;
import com.gauav.CampusPlus.entity.ComplaintPriority;
import com.gauav.CampusPlus.entity.ComplaintStatus;
import lombok.Data;

@Data
public class ComplaintResponse {

    private Long id;

    private String title;

    private String description;

    private String location;

    private ComplaintCategory category;

    private ComplaintStatus status;

    private ComplaintPriority priority;

    private Long studentId;

    private String studentName;

    private Long departmentId;

    private String departmentName;

    private Long assignedToId;

    private String assignedToName;
}