package com.gauav.CampusPlus.dto;

import com.gauav.CampusPlus.entity.UserRole;
import lombok.Data;

@Data
public class UserRequest {
    private String name;

    private String email;

    private UserRole role;

    private Long departmentId;
}
