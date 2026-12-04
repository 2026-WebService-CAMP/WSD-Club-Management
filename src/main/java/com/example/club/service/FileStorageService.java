package com.example.club.service;

import com.example.club.domain.Activity;
import com.example.club.domain.Attachment;
import com.example.club.exception.AttachmentNotFoundException;
import com.example.club.exception.FileStorageException;
import com.example.club.exception.InvalidFileException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class FileStorageService {
    private static final List<String> ALLOWED_EXTENSIONS = List.of(
            ".pdf", ".png", ".jpg", ".jpeg", ".gif", ".txt", ".md",
            ".hwp", ".hwpx", ".doc", ".docx", ".ppt", ".pptx", ".xls", ".xlsx", ".csv", ".zip");

    private final Path uploadDir;

    public FileStorageService(@Value("${file.upload-dir}") String uploadDir) {
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    public Attachment store(Activity activity, MultipartFile file) {
        validate(file);

        String original = cleanPath(file.getOriginalFilename());
        String stored = UUID.randomUUID() + extension(original);

        Path target = uploadDir.resolve(stored).normalize();
        if (!target.startsWith(uploadDir)) {
            throw new InvalidFileException("잘못된 파일 경로입니다.");
        }

        try {
            Files.createDirectories(uploadDir);
            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target);
            }
        } catch (IOException e) {
            throw new FileStorageException("파일을 저장하지 못했습니다: " + original, e);
        }

        return new Attachment(null, activity, original, stored, target.toString(), String.valueOf(file.getSize()));
    }

    public Resource load(Attachment attachment) {
        Path path = Paths.get(attachment.getFilePath()).normalize();
        if (!path.startsWith(uploadDir) || !Files.exists(path)) {
            throw new AttachmentNotFoundException("서버에 저장된 파일을 찾을 수 없습니다: " + attachment.getOriginalFilename());
        }
        return new FileSystemResource(path);
    }

    public void delete(Attachment attachment) {
        try {
            Files.deleteIfExists(Paths.get(attachment.getFilePath()).normalize());
        } catch (IOException e) {
            throw new FileStorageException("파일을 삭제하지 못했습니다: " + attachment.getOriginalFilename(), e);
        }
    }

    private void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("비어 있는 파일은 업로드할 수 없습니다.");
        }
        String original = cleanPath(file.getOriginalFilename());
        if (original.isBlank()) {
            throw new InvalidFileException("파일명이 없습니다.");
        }
        if (!ALLOWED_EXTENSIONS.contains(extension(original))) {
            throw new InvalidFileException("업로드할 수 없는 파일 형식입니다: " + original);
        }
    }

    private String cleanPath(String filename) {
        if (filename == null) {
            return "";
        }
        String name = filename.replace("\\", "/");
        return name.substring(name.lastIndexOf('/') + 1).trim();
    }

    private String extension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot == -1 ? "" : filename.substring(dot).toLowerCase();
    }
}
