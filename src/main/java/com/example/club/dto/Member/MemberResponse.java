package com.example.club.dto.Member;

public record MemberResponse(
        Long id,
        String studentNumber,
        String name,
        String department,
        String email,
        String phoneNumber
) {
}