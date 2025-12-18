package com.svr.attendmind.controller;

import com.svr.attendmind.dto.ApiResponse;
import com.svr.attendmind.dto.QRScanRequest;
import com.svr.attendmind.entity.Student;
import com.svr.attendmind.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    /**
     * Scan QR code and mark attendance
     * 
     * @param request QR scan request containing decoded QR data
     * @return Success message
     */
    @PostMapping("/attendance/scan")
    public ResponseEntity<ApiResponse<String>> scanAndMarkAttendance(@Valid @RequestBody QRScanRequest request) {
        try {
            String message = adminService.markAttendanceFromQR(request.getQrData());
            return ResponseEntity.ok(ApiResponse.success(message, null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all students in the system
     * 
     * @return List of all students
     */
    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<Student>>> getAllStudents() {
        try {
            List<Student> students = adminService.getAllStudents();
            return ResponseEntity.ok(ApiResponse.success(students));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
