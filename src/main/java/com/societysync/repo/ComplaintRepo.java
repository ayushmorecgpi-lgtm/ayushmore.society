package com.societysync.repo;
import com.societysync.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ComplaintRepo extends JpaRepository<Complaint,Long> { List<Complaint> findByResidentId(Long id); List<Complaint> findByAssignedToId(Long id); }
