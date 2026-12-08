package com.gauav.CampusPlus.dto;

import com.gauav.CampusPlus.entity.UserRole;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserUpdateRequest {


    @NotNull(message = "Name is required")
    @Size(min = 3, max = 50,
            message = "Name must be between 3 and 50 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotNull(message = "Role is required")
    private UserRole role;

    @NotNull(message = "Department ID is required")
    @Positive(message = "Department ID must be a positive number")
    private Long departmentId;

}
