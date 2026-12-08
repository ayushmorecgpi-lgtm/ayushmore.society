package com.societysync.model;
import jakarta.persistence.*; import java.time.LocalDateTime;
@Entity public class Notice {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 public String title;
 @Column(length=3000) public String message;
 public LocalDateTime createdAt=LocalDateTime.now();
 public Notice() {}
}
