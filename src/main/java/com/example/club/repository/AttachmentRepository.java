package com.example.club.repository;

import com.example.club.domain.Activity;
import com.example.club.domain.Attachment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttachmentRepository extends JpaRepository<Attachment, Long> {
    List<Attachment> findByActivityOrderByIdAsc(Activity activity);
}
