package com.example.club.repository;

import com.example.club.domain.Member;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByStudentNumber(String studentNumber);
    Page<Member> findByNameContaining(String name, Pageable pageable);
    Page<Member> findByDepartment(String department, Pageable pageable);
    Page<Member> findByDepartmentAndNameContaining(String department, String name, Pageable pageable);
}
