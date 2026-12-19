package com.example.club.repository;

import com.example.club.domain.Activity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    Page<Activity> findByClubIdAndTitleContaining(Long clubId, String title, Pageable pageable);
    Optional<Activity> findByIdAndClubId(Long id, Long clubId);
    Page<Activity> findByClubId(Long clubId, Pageable pageable);
}
