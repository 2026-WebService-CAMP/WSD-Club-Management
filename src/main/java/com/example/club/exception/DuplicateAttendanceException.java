package com.example.club.exception;

public class DuplicateAttendanceException extends RuntimeException {
    public DuplicateAttendanceException() {
        super("해당 회원의 활동 출석 기록이 이미 존재합니다.");
    }
}
