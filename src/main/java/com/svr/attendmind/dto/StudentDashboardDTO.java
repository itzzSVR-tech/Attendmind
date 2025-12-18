package com.svr.attendmind.dto;

public class StudentDashboardDTO {

    private String name;
    private String rollNumber;
    private long totalClasses;
    private long presentClasses;
    private double attendancePercentage;
    private int safeLeaves;

    public StudentDashboardDTO() {
    }

    public StudentDashboardDTO(String name, String rollNumber, long totalClasses,
            long presentClasses, double attendancePercentage, int safeLeaves) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.totalClasses = totalClasses;
        this.presentClasses = presentClasses;
        this.attendancePercentage = attendancePercentage;
        this.safeLeaves = safeLeaves;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }

    public long getTotalClasses() {
        return totalClasses;
    }

    public void setTotalClasses(long totalClasses) {
        this.totalClasses = totalClasses;
    }

    public long getPresentClasses() {
        return presentClasses;
    }

    public void setPresentClasses(long presentClasses) {
        this.presentClasses = presentClasses;
    }

    public double getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(double attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }

    public int getSafeLeaves() {
        return safeLeaves;
    }

    public void setSafeLeaves(int safeLeaves) {
        this.safeLeaves = safeLeaves;
    }
}