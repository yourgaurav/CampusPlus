package com.gauav.CampusPlus.dto;

import com.gauav.CampusPlus.entity.UserRole;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class UserRequest {

    @NotNull(message = "Name is required")
    @Size(min=3, max=50 , message="Name must be between 3 and 50 characters")
    private String name;

    @NotBlank(message="Email is required")
    @Email(message = "Please provide a valid email")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 72,
            message = "Password must be between 8 and 72 characters")
    private String password;



    @NotNull(message="Role is required")
    private UserRole role;

    @NotNull(message="Department ID is required")
    @Positive(message= "Department ID must be a positive number")
    private Long departmentId;
}
