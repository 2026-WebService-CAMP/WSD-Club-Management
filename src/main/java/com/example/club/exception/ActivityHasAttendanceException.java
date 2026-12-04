package com.example.club.exception;

public class ActivityHasAttendanceException extends RuntimeException {
    public ActivityHasAttendanceException(Long id) {
        super("출석 기록이 있는 활동은 삭제할 수 없습니다. 먼저 출석 기록을 삭제해주세요. ID: " + id);
    }
}
