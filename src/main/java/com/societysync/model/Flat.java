package com.societysync.model;
import jakarta.persistence.*;
@Entity public class Flat {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) public Building building;
 @Column(nullable=false) public String flatNumber;
 public Integer floorNumber; public Double monthlyMaintenance;
 public String occupancyStatus="OCCUPIED";
 public Flat() {}
}
