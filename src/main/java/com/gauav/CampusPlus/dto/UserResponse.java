package com.gauav.CampusPlus.dto;


import com.gauav.CampusPlus.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data

public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private UserRole role;
    private Long departmentId;
    private String departmentName;

}
