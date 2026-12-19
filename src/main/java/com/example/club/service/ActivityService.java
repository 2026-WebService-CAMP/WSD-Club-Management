package com.example.club.service;

import com.example.club.domain.Activity;
import com.example.club.domain.Attachment;
import com.example.club.dto.Activity.ActivityRequest;
import com.example.club.dto.Activity.ActivityResponse;
import com.example.club.exception.ActivityHasAttendanceException;
import com.example.club.exception.ActivityNotFoundException;
import com.example.club.repository.ActivityRepository;
import com.example.club.repository.AttachmentRepository;
import com.example.club.repository.AttendanceRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ActivityService {
    private final ActivityRepository repository;
    private final AttendanceRepository attendanceRepository;
    private final AttachmentRepository attachmentRepository;
    private final FileStorageService storageService;

    private final ClubService clubs;

    public ActivityService(ClubService clubs, ActivityRepository repository, AttendanceRepository attendanceRepository,
                           AttachmentRepository attachmentRepository, FileStorageService storageService) {
        this.clubs = clubs;
        this.repository = repository;
        this.attendanceRepository = attendanceRepository;
        this.attachmentRepository = attachmentRepository;
        this.storageService = storageService;
    }

    public Page<ActivityResponse> list(String title, Pageable pageable) {
        Page<Activity> activities;
        if (title.isBlank()) {
            activities = repository.findByClubId(clubs.currentId(), pageable);
        } else {
            activities = repository.findByClubIdAndTitleContaining(clubs.currentId(), title, pageable);
        }
        return activities.map(this::toResponse);
    }

    public ActivityResponse findById(Long id) {
        return toResponse(getActivity(id));
    }

    public Activity getActivity(Long id) {
        return repository.findByIdAndClubId(id, clubs.currentId()).orElseThrow(() -> new ActivityNotFoundException(id));
    }

    @Transactional
    public ActivityResponse create(ActivityRequest request) {
        Activity saved = repository.save(new Activity(null, clubs.currentId(), request.title(), request.description(),
                request.activityDate(), request.location(), request.reportContent()));
        return toResponse(saved);
    }

    @Transactional
    public ActivityResponse update(Long id, ActivityRequest request) {
        Activity activity = getActivity(id);
        activity.update(request.title(), request.description(), request.location(),
                request.reportContent(), request.activityDate());
        return toResponse(activity);
    }

    @Transactional
    public void delete(Long id) {
        Activity activity = getActivity(id);
        if (!attendanceRepository.findByActivity(activity).isEmpty()) {
            throw new ActivityHasAttendanceException(id);
        }
        List<Attachment> attachments = attachmentRepository.findByActivityOrderByIdAsc(activity);
        for (Attachment attachment : attachments) {
            attachmentRepository.delete(attachment);
        }
        repository.delete(activity);
        for (Attachment attachment : attachments) {
            storageService.delete(attachment);
        }
    }

    private ActivityResponse toResponse(Activity activity) {
        return new ActivityResponse(
                activity.getId(),
                activity.getTitle(),
                activity.getDescription(),
                activity.getActivityDate(),
                activity.getLocation(),
                activity.getReportContent());
    }
}
