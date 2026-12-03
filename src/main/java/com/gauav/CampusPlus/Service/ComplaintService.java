package com.gauav.CampusPlus.Service;

import com.gauav.CampusPlus.entity.Department;
import com.gauav.CampusPlus.entity.User;
import com.gauav.CampusPlus.entity.UserRole;
import com.gauav.CampusPlus.exception.DepartmentNotFoundException;
import com.gauav.CampusPlus.exception.UserNotFoundException;
import com.gauav.CampusPlus.repository.ComplaintRepository;
import com.gauav.CampusPlus.repository.DepartmentRepository;
import com.gauav.CampusPlus.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class ComplaintService {
    private final ComplaintRepository complaintRepository;
    private final DepartmentRepository departmentRepository;
    private final UserRepository userRepository;

    public ComplaintService(ComplaintRepository complaintRepository, DepartmentRepository departmentRepository, UserRepository userRepository) {
        this.complaintRepository = complaintRepository;
        this.departmentRepository = departmentRepository;
        this.userRepository = userRepository;
    }

    private Department findDepartmentById(Long departmentId){

        return departmentRepository.findById(departmentId)
                .orElseThrow( () -> new DepartmentNotFoundException("Department not found with ID:" + departmentId)

                );
    }

    private User findStudentById(Long studentId){
        User student = userRepository.findById(studentId)

                .orElseThrow(() -> new UserNotFoundException("User not found with ID:" + studentId)

                );

        if(student.getRole() != UserRole.STUDENT){
            throw new IllegalArgumentException("Only students can submit complaints");
        }
        return student;
    }
}

