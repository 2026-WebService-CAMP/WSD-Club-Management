package com.example.club.exception;

public class DuplicateStudentNumberException extends RuntimeException {
    public DuplicateStudentNumberException() {
        super("이미 사용 중인 학번입니다.");
    }
}
