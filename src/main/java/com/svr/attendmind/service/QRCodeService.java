package com.svr.attendmind.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class QRCodeService {

    @Value("${qrcode.width:300}")
    private int qrCodeWidth;

    @Value("${qrcode.height:300}")
    private int qrCodeHeight;

    /**
     * Generates a QR code for a student containing their ID and current timestamp
     * @param studentId The unique identifier of the student
     * @return Base64-encoded PNG image string
     */
    public String generateStudentQRCode(Long studentId) {
        try {
            // Create QR data: studentId|timestamp
            // Format: "STUDENT_ID:123|TIMESTAMP:2025-12-18T12:17:21"
            String qrData = String.format("STUDENT_ID:%d|TIMESTAMP:%s", 
                                        studentId, 
                                        LocalDateTime.now().toString());

            // Generate QR Code
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrData, BarcodeFormat.QR_CODE, 
                                                      qrCodeWidth, qrCodeHeight);

            // Convert to image
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);
            byte[] qrCodeBytes = outputStream.toByteArray();

            // Encode to Base64
            return Base64.getEncoder().encodeToString(qrCodeBytes);

        } catch (WriterException | IOException e) {
            throw new RuntimeException("Failed to generate QR code for student ID: " + studentId, e);
        }
    }

    /**
     * Parses QR code data to extract student ID and timestamp
     * @param qrData The decoded QR string
     * @return Array containing [studentId, timestamp]
     */
    public String[] parseQRData(String qrData) {
        try {
            // Expected format: "STUDENT_ID:123|TIMESTAMP:2025-12-18T12:17:21"
            String[] parts = qrData.split("\\|");
            
            String studentIdPart = parts[0].split(":")[1];
            String timestampPart = parts[1].split(":", 2)[1];
            
            return new String[]{studentIdPart, timestampPart};
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid QR code format", e);
        }
    }
}
