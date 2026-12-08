package com.societysync.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity public class Complaint {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public AppUser resident;
 public String category;
 @Column(length=2000) public String description;
 public String status="SUBMITTED";
 @ManyToOne public AppUser assignedTo;
 public String resolutionRemarks;
 public LocalDateTime createdAt=LocalDateTime.now();
 public Complaint() {}
}
