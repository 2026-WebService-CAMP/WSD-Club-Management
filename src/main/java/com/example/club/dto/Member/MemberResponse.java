package com.example.club.dto.Member;

import com.example.club.domain.Member;

public record MemberResponse(
        Long id,
        String studentNumber,
        String name,
        String department,
        String email,
        String phoneNumber
) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getStudentNumber(), member.getName(),
                member.getDepartment(), member.getEmail(), member.getPhoneNumber());
    }
}
