package com.svr.attendmind.service;

import com.svr.attendmind.dto.StudentDashboardDTO;
// import com.svr.attendmind.entity.AttendanceRecord;
import com.svr.attendmind.entity.Student;
import com.svr.attendmind.repository.AttendanceRecordRepository;
import com.svr.attendmind.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRecordRepository attendanceRecordRepository;

    @Autowired
    private StudentRepository studentRepository;

    /**
     * Calculates the current attendance percentage for a student
     * 
     * @param studentId The unique identifier of the student
     * @return Attendance percentage (0-100)
     */
    public double calculateAttendancePercentage(Long studentId) {
        long totalClasses = attendanceRecordRepository.countTotalByStudentId(studentId);

        if (totalClasses == 0) {
            return 0.0;
        }

        long presentClasses = attendanceRecordRepository.countPresentByStudentId(studentId);

        return (presentClasses * 100.0) / totalClasses;
    }

    /**
     * Calculates how many classes a student can miss while maintaining 85%
     * attendance
     * 
     * ALGORITHM EXPLANATION:
     * ---------------------
     * Goal: Find maximum leaves (L) where attendance stays >= 85%
     * 
     * Formula: (Present / (Total + L)) >= 0.85
     * 
     * Rearranging:
     * Present >= 0.85 * (Total + L)
     * Present >= 0.85 * Total + 0.85 * L
     * Present - 0.85 * Total >= 0.85 * L
     * L <= (Present - 0.85 * Total) / 0.85
     * 
     * Simplified:
     * L <= (Present / 0.85) - Total
     * 
     * @param studentId The unique identifier of the student
     * @return Maximum number of classes that can be missed
     */
    public int calculateSafeLeaves(Long studentId) {
        long totalClasses = attendanceRecordRepository.countTotalByStudentId(studentId);
        long presentClasses = attendanceRecordRepository.countPresentByStudentId(studentId);

        // If no classes attended, cannot miss any
        if (totalClasses == 0 || presentClasses == 0) {
            return 0;
        }

        // Calculate using the formula: L = (Present / 0.85) - Total
        double maxLeaves = (presentClasses / 0.85) - totalClasses;

        // Return the floor value (cannot take partial leaves)
        // If negative, it means already below 85%, so return 0
        return Math.max(0, (int) Math.floor(maxLeaves));
    }

    /**
     * Gets the complete dashboard data for a student
     * 
     * @param studentId The unique identifier of the student
     * @return StudentDashboardDTO containing all attendance statistics
     */
    public StudentDashboardDTO getStudentDashboard(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + studentId));

        long totalClasses = attendanceRecordRepository.countTotalByStudentId(studentId);
        long presentClasses = attendanceRecordRepository.countPresentByStudentId(studentId);
        double attendancePercentage = calculateAttendancePercentage(studentId);
        int safeLeaves = calculateSafeLeaves(studentId);

        return new StudentDashboardDTO(
                student.getName(),
                student.getRollNumber(),
                totalClasses,
                presentClasses,
                attendancePercentage,
                safeLeaves);
    }
}
