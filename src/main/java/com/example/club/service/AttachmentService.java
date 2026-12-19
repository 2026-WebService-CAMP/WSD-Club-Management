package com.example.club.service;

import com.example.club.domain.Activity;
import com.example.club.domain.Attachment;
import com.example.club.dto.Attachment.AttachmentResponse;
import com.example.club.dto.DownloadFile;
import com.example.club.exception.ActivityNotFoundException;
import com.example.club.exception.AttachmentNotFoundException;
import com.example.club.exception.InvalidFileException;
import com.example.club.repository.ActivityRepository;
import com.example.club.repository.AttachmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
public class AttachmentService {
    private final AttachmentRepository repository;
    private final ActivityRepository activityRepository;
    private final FileStorageService storageService;

    private final ClubService clubs;

    public AttachmentService(ClubService clubs, AttachmentRepository repository, ActivityRepository activityRepository,
                             FileStorageService storageService) {
        this.clubs = clubs;
        this.repository = repository;
        this.activityRepository = activityRepository;
        this.storageService = storageService;
    }

    public List<AttachmentResponse> list(Long activityId) {
        Activity activity = getActivity(activityId);
        return repository.findByActivityOrderByIdAsc(activity).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<AttachmentResponse> upload(Long activityId, List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new InvalidFileException("업로드할 파일을 선택해주세요.");
        }
        Activity activity = getActivity(activityId);

        List<Attachment> storedFiles = new ArrayList<>();
        try {
            for (MultipartFile file : files) {
                Attachment attachment = storageService.store(activity, file);
                storedFiles.add(attachment);
                repository.save(attachment);
            }
        } catch (RuntimeException e) {
            for (Attachment attachment : storedFiles) {
                storageService.delete(attachment);
            }
            throw e;
        }
        return storedFiles.stream().map(this::toResponse).toList();
    }

    public DownloadFile download(Long id) {
        Attachment attachment = getAttachment(id);
        return new DownloadFile(attachment.getOriginalFilename(), storageService.load(attachment));
    }

    @Transactional
    public void delete(Long id) {
        Attachment attachment = getAttachment(id);
        repository.delete(attachment);
        storageService.delete(attachment);
    }

    private Attachment getAttachment(Long id) {
        return repository.findByIdAndActivity_ClubId(id, clubs.currentId()).orElseThrow(() -> new AttachmentNotFoundException(id));
    }

    private Activity getActivity(Long id) {
        return activityRepository.findByIdAndClubId(id, clubs.currentId()).orElseThrow(() -> new ActivityNotFoundException(id));
    }

    private AttachmentResponse toResponse(Attachment attachment) {
        return new AttachmentResponse(
                attachment.getId(),
                attachment.getOriginalFilename(),
                null,
                Long.valueOf(attachment.getFileSize()));
    }
}
