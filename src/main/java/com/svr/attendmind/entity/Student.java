package com.svr.attendmind.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "students")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(unique = true, nullable = false)
    private String rollNumber;

    @Column(nullable = false)
    private String department;

    @Column(nullable = false)
    private Integer semester;

    // One-to-One relationship with User
    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    // One-to-Many relationship with AttendanceRecord
    @OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AttendanceRecord> attendanceRecords = new ArrayList<>();

    // Explicit getters for fields that are causing issues
    public String getName() {
        return name;
    }

    public String getRollNumber() {
        return rollNumber;
    }
}
