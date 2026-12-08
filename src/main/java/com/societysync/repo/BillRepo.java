package com.societysync.repo;
import com.societysync.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface BillRepo extends JpaRepository<MaintenanceBill,Long> { List<MaintenanceBill> findByStatus(String status); }
