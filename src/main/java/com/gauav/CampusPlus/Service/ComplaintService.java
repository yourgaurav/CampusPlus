package com.gauav.CampusPlus.Service;

import com.gauav.CampusPlus.dto.ComplaintRequest;
import com.gauav.CampusPlus.dto.ComplaintResponse;
import com.gauav.CampusPlus.entity.*;
import com.gauav.CampusPlus.exception.ComplaintNotFoundException;
import com.gauav.CampusPlus.exception.DepartmentNotFoundException;
import com.gauav.CampusPlus.exception.UserNotFoundException;
import com.gauav.CampusPlus.repository.ComplaintRepository;
import com.gauav.CampusPlus.repository.DepartmentRepository;
import com.gauav.CampusPlus.repository.UserRepository;
import com.gauav.CampusPlus.specification.ComplaintSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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

    @Transactional
    public ComplaintResponse createComplaint(
            ComplaintRequest request,
            Long studentId){
        Department department = findDepartmentById(request.getDepartmentId());
        User user = findStudentById(studentId);
        Complaint complaint = new Complaint();

        complaint.setTitle(request.getTitle());
        complaint.setDescription(request.getDescription());
        complaint.setLocation(request.getLocation());
        complaint.setCategory(request.getCategory());
        complaint.setPriority(request.getPriority());

        complaint.setStatus(complaint.getStatus());
        complaint.setDepartment(department);
        complaint.setStudent(user);
        complaint.setAssignedTo(null);

        Complaint savedComplaint = complaintRepository.save(complaint);
        return mapToComplaintResponse(savedComplaint);

    }

    private ComplaintResponse mapToComplaintResponse(Complaint complaint){
        ComplaintResponse complaintResponse = new ComplaintResponse();

        complaintResponse.setId(complaint.getId());
        complaintResponse.setTitle(complaint.getTitle());
        complaintResponse.setDescription(complaint.getDescription());
        complaintResponse.setLocation(complaint.getLocation());
        complaintResponse.setCategory(complaint.getCategory());
        complaintResponse.setPriority(complaint.getPriority());
        complaintResponse.setStatus(ComplaintStatus.OPEN);

        complaintResponse.setStudentId(complaint.getStudent().getId());
        complaintResponse.setStudentName(complaint.getStudent().getName());

        complaintResponse.setDepartmentId(complaint.getDepartment().getId());
        complaintResponse.setDepartmentName(complaint.getDepartment().getName());

        if(complaint.getAssignedTo() != null){
            complaintResponse.setAssignedToId(complaint.getAssignedTo().getId());
            complaintResponse.setAssignedToName(complaint.getAssignedTo().getName());
        }

        return complaintResponse;

    }

    @Transactional(readOnly = true)
    public ComplaintResponse getComplaintById(Long complaintId){

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found with ID:"+ complaintId));
        return mapToComplaintResponse(complaint);
    }

    @Transactional(readOnly = true)
    public List<ComplaintResponse> getAllComplaints(){
        List<Complaint> complaints = complaintRepository.findAll();

        return complaints.stream()
                .map(this::mapToComplaintResponse)
                .toList();
    }



    private Specification<Complaint> buildSpecification(
            ComplaintStatus status,
            ComplaintCategory category,
            ComplaintPriority priority,
            Long departmentId,
            Long studentId,
            Long assignedToId
            ) {

        Specification<Complaint> specification =
                (root, query, criteriaBuilder) ->
                        criteriaBuilder.conjunction();

        if (status != null) {
            specification = specification.and(
                    ComplaintSpecification.hasStatus(status)
            );
        }

        if (category != null) {
            specification = specification.and(
                    ComplaintSpecification.hasCategory(category)
            );

        }
        if (priority != null) {
            specification = specification.and(
                    ComplaintSpecification.hasPriority(priority)
            );
        }

        if(departmentId != null){
            specification=specification.and(
                    ComplaintSpecification.hasDepartment(departmentId)
            );
        }

        if(studentId != null){
            specification=specification.and(
                    ComplaintSpecification.hasStudent(studentId)
            );
        }

        if(assignedToId != null){
            specification = specification.and(
                    ComplaintSpecification.hasAssignedStaff(assignedToId)
            );
        }

        return specification;
    }


    @Transactional(readOnly = true)
    public List<ComplaintResponse> filterComplaints(
            ComplaintStatus status,
            ComplaintCategory category,
            ComplaintPriority priority,
            Long departmentId,
            Long studentId,
            Long assignedToId
            ) {

        Specification<Complaint> specification =
                buildSpecification(status, category, priority,departmentId,studentId,assignedToId);

        List<Complaint> complaints =
                complaintRepository.findAll(specification);

        return complaints.stream()
                .map(this::mapToComplaintResponse)
                .toList();
    }

}

