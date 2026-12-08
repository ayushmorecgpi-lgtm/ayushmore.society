package com.societysync.model;
import jakarta.persistence.*;
@Entity public class Building {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false) public String name;
 public String address; public Integer totalFlats;
 public Building() {}
}
