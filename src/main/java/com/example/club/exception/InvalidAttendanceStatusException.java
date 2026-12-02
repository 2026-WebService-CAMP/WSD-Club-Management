package com.example.club.exception;

public class InvalidAttendanceStatusException extends RuntimeException {
    public InvalidAttendanceStatusException(String status) {
        super("출석 상태는 출석, 지각, 결석, 공결 중 하나여야 합니다. 입력값: " + status);
    }
}
