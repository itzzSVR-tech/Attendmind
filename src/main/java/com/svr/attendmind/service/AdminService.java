package com.svr.attendmind.service;

import com.svr.attendmind.entity.AttendanceRecord;
import com.svr.attendmind.entity.Student;
import com.svr.attendmind.repository.AttendanceRecordRepository;
import com.svr.attendmind.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class AdminService {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AttendanceRecordRepository attendanceRecordRepository;

    @Autowired
    private QRCodeService qrCodeService;

    @Value("${qrcode.validity.minutes:5}")
    private int qrValidityMinutes;

    /**
     * Marks attendance from a scanned QR code
     * Validates timestamp and checks for duplicate entries
     * 
     * @param qrData The decoded QR string from the scan
     * @return Success message
     */
    @Transactional
    public String markAttendanceFromQR(String qrData) {
        // Parse QR data
        String[] parsedData = qrCodeService.parseQRData(qrData);
        Long studentId = Long.parseLong(parsedData[0]);
        LocalDateTime qrTimestamp = LocalDateTime.parse(parsedData[1]);

        // Validate QR code timestamp (check if within validity period)
        long minutesDifference = ChronoUnit.MINUTES.between(qrTimestamp, LocalDateTime.now());
        if (minutesDifference > qrValidityMinutes) {
            throw new RuntimeException("QR code has expired. Please generate a new one.");
        }

        if (minutesDifference < 0) {
            throw new RuntimeException("Invalid QR code timestamp.");
        }

        // Find student
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found with ID: " + studentId));

        // Check if already marked today
        LocalDate today = LocalDate.now();
        attendanceRecordRepository.findByStudentAndDate(student, today)
                .ifPresent(record -> {
                    throw new RuntimeException("Attendance already marked for student " +
                            student.getRollNumber() + " today.");
                });

        // Create new attendance record
        AttendanceRecord record = new AttendanceRecord();
        record.setStudent(student);
        record.setDate(today);
        record.setStatus(AttendanceRecord.Status.PRESENT);
        record.setMarkedAt(LocalDateTime.now());

        attendanceRecordRepository.save(record);

        return String.format("Attendance marked successfully for %s (%s)",
                student.getName(), student.getRollNumber());
    }

    /**
     * Gets all students in the system
     * 
     * @return List of all students
     */
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
}
