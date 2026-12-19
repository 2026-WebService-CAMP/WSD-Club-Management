package com.example.club.repository;

import com.example.club.domain.Activity;
import com.example.club.domain.Attendance;
import com.example.club.domain.Member;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    Page<Attendance> findByActivity(Activity activity, Pageable pageable);

    List<Attendance> findByActivity(Activity activity);

    Optional<Attendance> findByMemberAndActivity(Member member, Activity activity);
    Optional<Attendance> findByIdAndActivity_ClubId(Long id, Long clubId);
}
