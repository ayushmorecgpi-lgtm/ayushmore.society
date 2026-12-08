package com.societysync.model;
import jakarta.persistence.*; import java.time.LocalDate;
@Entity public class MaintenanceBill {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Flat flat;
 public String billMonth; public Double amount; public LocalDate dueDate;
 public String status="UNPAID";
 public MaintenanceBill() {}
}
