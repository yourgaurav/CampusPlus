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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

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
    public Page<ComplaintResponse> filterComplaints(
            ComplaintStatus status,
            ComplaintCategory category,
            ComplaintPriority priority,
            Long departmentId,
            Long studentId,
            Long assignedToId,
            int page,
            int size,
            String sortBy,
            String direction
            ) {

         Set<String> allowedSortFields = Set.of(
                 "id",
                 "title",
                 "status",
                 "priority",
                 "category"
         );

         if(!allowedSortFields.contains(sortBy)){
             throw new IllegalArgumentException("Invalid sort field");

         }

         if(page<0){
             throw new IllegalArgumentException("Page number must be greater than or equal to 0");

         }

         if(size < 1 || size>50){
             throw new IllegalArgumentException("Page size must be between 1 and 50");
         }

         Sort.Direction sortDirection =
                   Sort.Direction.fromString(direction);

         Pageable pageable = PageRequest.of(

                 page,
                 size,
                 Sort.by(sortDirection,sortBy)

        );


        Specification<Complaint> specification =
                buildSpecification(status, category, priority,departmentId,studentId,assignedToId);


        Page<Complaint> complaints = complaintRepository.findAll(specification,pageable);
        return complaints.map(this::mapToComplaintResponse);
    }

    @Transactional
    public ComplaintResponse assignComplaint(Long complaintId , Long staffId){
        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found with ID:" + complaintId));

        User staff  = userRepository.findById(staffId)
                .orElseThrow(() -> new UserNotFoundException("Staff not found with ID:" + staffId));

        if(staff.getRole() != UserRole.STAFF){
            throw new IllegalArgumentException(
                    "Only staff members can be assigned complaints"
            );
        }

        if(staff.getDepartment() == null ||  !staff.getDepartment().getId().equals(complaint.getDepartment().getId())){
            throw new IllegalArgumentException("staff member must belong to the complaint department");
        }

        complaint.setAssignedTo(staff);
        complaint.setStatus(ComplaintStatus.ASSIGNED);
        Complaint savedComplaint = complaintRepository.save(complaint);

        return mapToComplaintResponse(savedComplaint);

    }

    private boolean isValidStatusTransition(ComplaintStatus currentStatus , ComplaintStatus newStatus){

        return switch(currentStatus){
            case OPEN ->
                        newStatus == ComplaintStatus.ASSIGNED || newStatus == ComplaintStatus.REJECTED;

            case ASSIGNED ->
                         newStatus == ComplaintStatus.IN_PROGRESS || newStatus == ComplaintStatus.REJECTED;

            case IN_PROGRESS ->
                        newStatus == ComplaintStatus.RESOLVED;

            case RESOLVED ->
                        newStatus == ComplaintStatus.CLOSED;

            case CLOSED,REJECTED -> false;

        };

    }

    @Transactional
    public ComplaintResponse updateComplaintStatus(
            Long complaintId,
            ComplaintStatus newStatus
    ){

        Complaint complaint = complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ComplaintNotFoundException("Complaint not found with ID:" + complaintId));

        if(!isValidStatusTransition(complaint.getStatus(), newStatus)){
            throw new IllegalArgumentException(
                    "Invalid status transition from"
                       + complaint.getStatus()
                       + "to" + newStatus
            );
        }

        complaint.setStatus(newStatus);

        Complaint savedComplaint =
                complaintRepository.save(complaint);

        return mapToComplaintResponse(savedComplaint);
    }

}

