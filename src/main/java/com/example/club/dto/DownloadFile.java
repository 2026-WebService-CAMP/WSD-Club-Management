package com.example.club.dto;

import org.springframework.core.io.Resource;

public record DownloadFile(
        String originalName,
        Resource resource
) {
}
