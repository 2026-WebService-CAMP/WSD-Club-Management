package com.example.club.dto.Member;

import jakarta.validation.constraints.*;

public record MemberRequest(

        @NotBlank(message = "학번을 입력해주세요.")
        String studentNumber,

        @NotBlank(message = "이름을 입력해주세요.")
        String name,

        @NotBlank(message = "학부를 입력해주세요.")
        String department,

        @Email(message = "올바른 이메일 형식이 아닙니다.")
        String email,

        String phoneNumber

) {
}