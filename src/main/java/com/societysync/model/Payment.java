package com.societysync.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity public class Payment {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public MaintenanceBill bill;
 public Double amount; public String mode; public String reference;
 public LocalDateTime paidAt=LocalDateTime.now();
 public Payment() {}
}
