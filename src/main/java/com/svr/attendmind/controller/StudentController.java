package com.svr.attendmind.controller;

import com.svr.attendmind.dto.ApiResponse;
import com.svr.attendmind.dto.StudentDashboardDTO;
import com.svr.attendmind.service.AttendanceService;
import com.svr.attendmind.service.QRCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Autowired
    private QRCodeService qrCodeService;

    @Autowired
    private AttendanceService attendanceService;

    /**
     * Generate QR code for a student
     * 
     * @param studentId The unique identifier of the student
     * @return Base64-encoded QR code image
     */
    @GetMapping("/{studentId}/qr")
    public ResponseEntity<ApiResponse<String>> generateQRCode(@PathVariable Long studentId) {
        try {
            String qrCodeBase64 = qrCodeService.generateStudentQRCode(studentId);
            return ResponseEntity.ok(ApiResponse.success("QR code generated successfully", qrCodeBase64));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get student dashboard with attendance statistics
     * 
     * @param studentId The unique identifier of the student
     * @return Dashboard data including attendance percentage and safe leaves
     */
    @GetMapping("/{studentId}/dashboard")
    public ResponseEntity<ApiResponse<StudentDashboardDTO>> getDashboard(@PathVariable Long studentId) {
        try {
            StudentDashboardDTO dashboard = attendanceService.getStudentDashboard(studentId);
            return ResponseEntity.ok(ApiResponse.success(dashboard));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
