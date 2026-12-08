package com.societysync.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity public class Visitor {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String visitorName; public String phone; public String purpose;
 @ManyToOne public Flat flat;
 public LocalDateTime entryTime=LocalDateTime.now(); public LocalDateTime exitTime;
 public Visitor() {}
}
