package com.svr.attendmind.repository;

import com.svr.attendmind.entity.AttendanceRecord;
import com.svr.attendmind.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {
    
    // Find all attendance records for a student
    List<AttendanceRecord> findByStudentId(Long studentId);
    
    // Check if attendance already marked for a student on a specific date
    Optional<AttendanceRecord> findByStudentAndDate(Student student, LocalDate date);
    
    // Count total classes for a student
    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.student.id = :studentId")
    long countTotalByStudentId(@Param("studentId") Long studentId);
    
    // Count present records for a student
    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.student.id = :studentId AND a.status = 'PRESENT'")
    long countPresentByStudentId(@Param("studentId") Long studentId);
}
