package com.community.uaspbm.model;

public class AttendanceRecord {
    public static final String TYPE_CHECK_IN = "CHECK_IN";
    public static final String TYPE_CHECK_OUT = "CHECK_OUT";
    public static final String STATUS_ON_TIME = "TEPAT_WAKTU";
    public static final String STATUS_LATE = "TERLAMBAT";
    public static final String STATUS_DONE = "SELESAI";

    private final int id;
    private final int userId;
    private final String attendanceDate;
    private final String attendanceTime;
    private final String attendanceType;
    private final double latitude;
    private final double longitude;
    private final String address;
    private final String note;
    private final String status;
    private final String createdAt;

    public AttendanceRecord(int id, int userId, String attendanceDate, String attendanceTime, String attendanceType, double latitude, double longitude, String address, String note, String status, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.attendanceDate = attendanceDate;
        this.attendanceTime = attendanceTime;
        this.attendanceType = attendanceType;
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
        this.note = note;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getAttendanceDate() {
        return attendanceDate;
    }

    public String getAttendanceTime() {
        return attendanceTime;
    }

    public String getAttendanceType() {
        return attendanceType;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public String getAddress() {
        return address;
    }

    public String getNote() {
        return note;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
