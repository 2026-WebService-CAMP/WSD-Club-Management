package com.example.club.dto.Member;

import com.example.club.domain.Member;

public record MemberResponse(
        Long id,
        String studentNumber,
        String name,
        String department,
        String email,
        String phoneNumber,
        boolean clubAdmin
) {
    public static MemberResponse from(Member member, boolean manage) {
        return new MemberResponse(member.getId(), manage ? member.getStudentNumber() : null, member.getName(),
                member.getDepartment(), manage ? member.getEmail() : null, manage ? member.getPhoneNumber() : null,
                member.isClubAdmin());
    }
}
