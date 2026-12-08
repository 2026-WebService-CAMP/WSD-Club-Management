package com.example.club.dto.Attendance;

public record AttendanceResponse(
        Long id,
        Long memberId,
        String memberName,
        String activityId,
        String status
) {
}
