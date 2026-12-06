package com.gauav.CampusPlus.specification;

import com.gauav.CampusPlus.entity.Complaint;
import com.gauav.CampusPlus.entity.ComplaintCategory;
import com.gauav.CampusPlus.entity.ComplaintPriority;
import com.gauav.CampusPlus.entity.ComplaintStatus;
import org.springframework.data.jpa.domain.Specification;

public class ComplaintSpecification {

    public static Specification<Complaint> hasStatus(
            ComplaintStatus status){


        return (root,query,criteriaBuilder) ->
                criteriaBuilder.equal(root.get("status"), status);

    }

    public static Specification<Complaint> hasCategory(
            ComplaintCategory category){

        return (root,query,critriaBuilder) ->
                 critriaBuilder.equal(root.get("category"), category);
    }

    public static Specification<Complaint> hasPriority(
            ComplaintPriority priority){

        return (root , query , criteriaBuilder) ->
                criteriaBuilder.equal(root.get("priority"), priority);

    }

    public static Specification<Complaint> hasDepartment(
            Long departmentId){
        return (root , query , criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("department").get("id"), departmentId
                );
    }

    public static Specification<Complaint> hasStudent(Long studentId){
        return (root , query , criteriaBuilder) ->
                criteriaBuilder.equal(root.get("student").get("id"), studentId);
    }

    public static Specification<Complaint> hasAssignedStaff(Long assignedStaffToId){

        return (root , query , criteriaBuilder) ->
                criteriaBuilder.equal(
                        root.get("assignedTo").get("id"), assignedStaffToId
                );
    }




    // root represent the complaint entity/table
    // query represent the query being constructed
    //criteriabuilder creates query conditions
    // root.get("status") access the status field
    // equal checks equality


}
