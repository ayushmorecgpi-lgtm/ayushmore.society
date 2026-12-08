package com.societysync.repo;
import com.societysync.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PaymentRepo extends JpaRepository<Payment,Long> {  }
