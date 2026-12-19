package com.example.club.repository;

import com.example.club.domain.Member;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByClubIdAndStudentNumber(Long clubId, String studentNumber);
    Page<Member> findByClubIdAndNameContaining(Long clubId, String name, Pageable pageable);
    Page<Member> findByClubIdAndDepartment(Long clubId, String department, Pageable pageable);
    Page<Member> findByClubIdAndDepartmentAndNameContaining(Long clubId, String department, String name, Pageable pageable);
    Optional<Member> findByIdAndClubId(Long id, Long clubId);
    Page<Member> findByClubId(Long clubId, Pageable pageable);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<Member> findForUpdateByIdAndClubId(Long id, Long clubId);

    java.util.List<Member> findByEmailIgnoreCase(String email);
}
