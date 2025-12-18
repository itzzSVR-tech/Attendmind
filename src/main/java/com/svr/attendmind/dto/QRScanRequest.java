package com.svr.attendmind.dto;

import jakarta.validation.constraints.NotBlank;

public class QRScanRequest {

    @NotBlank(message = "QR data is required")
    private String qrData;

    public QRScanRequest() {
    }

    public QRScanRequest(String qrData) {
        this.qrData = qrData;
    }

    public String getQrData() {
        return qrData;
    }

    public void setQrData(String qrData) {
        this.qrData = qrData;
    }
}