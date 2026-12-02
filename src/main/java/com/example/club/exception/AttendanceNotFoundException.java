package com.example.club.exception;

public class AttendanceNotFoundException extends RuntimeException {
    public AttendanceNotFoundException(Long id) {
        super("출석 기록을 찾을 수 없습니다. ID: " + id);
    }
}
