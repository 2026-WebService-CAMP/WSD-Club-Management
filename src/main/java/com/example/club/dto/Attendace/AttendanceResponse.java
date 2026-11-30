package com.example.club.dto.Attendace;

public record AttendanceResponse(
        Long id,
        Long memberId,
        String memberName,
        String activityId,
        String status
) {
}
