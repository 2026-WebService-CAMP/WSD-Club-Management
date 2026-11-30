package com.example.club.dto.Attachment;

public record AttachmentResponse(
        Long id,
        String originalFilename,
        String contentType,
        Long fileSize
) {
}
