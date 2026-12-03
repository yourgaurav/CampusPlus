package com.gauav.CampusPlus.repository;

import com.gauav.CampusPlus.entity.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {
}
