package com.splitease.files.service;

import com.splitease.files.dto.FileDto;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface FileStorageService {
    FileDto storeFile(MultipartFile file, UUID userId);
    Resource loadFileAsResource(UUID fileId);
    String getContentType(UUID fileId);
}
