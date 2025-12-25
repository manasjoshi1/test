package com.splitease.files.service;

import com.splitease.common.exception.ResourceNotFoundException;
import com.splitease.common.exception.ValidationException;
import com.splitease.files.config.FileStorageConfig;
import com.splitease.files.dto.FileDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageServiceImpl implements FileStorageService {
    
    private final FileStorageConfig config;
    
    // Simple in-memory metadata store (in production, use database)
    private final Map<UUID, FileMetadata> fileMetadata = new ConcurrentHashMap<>();
    
    private record FileMetadata(String originalName, String contentType, long size, Instant createdAt) {}
    
    @Override
    public FileDto storeFile(MultipartFile file, UUID userId) {
        String originalName = StringUtils.cleanPath(file.getOriginalFilename());
        
        if (originalName.contains("..")) {
            throw new ValidationException("Invalid file path: " + originalName);
        }
        
        UUID fileId = UUID.randomUUID();
        String extension = getExtension(originalName);
        String storedName = fileId.toString() + (extension.isEmpty() ? "" : "." + extension);
        
        try {
            Path targetLocation = config.getUploadPath().resolve(storedName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            
            FileMetadata metadata = new FileMetadata(
                    originalName,
                    file.getContentType(),
                    file.getSize(),
                    Instant.now()
            );
            fileMetadata.put(fileId, metadata);
            
            log.info("File stored: {} as {} by user {}", originalName, fileId, userId);
            
            return FileDto.builder()
                    .id(fileId)
                    .originalName(originalName)
                    .contentType(file.getContentType())
                    .size(file.getSize())
                    .url("/api/files/" + fileId)
                    .createdAt(metadata.createdAt())
                    .build();
        } catch (IOException e) {
            throw new RuntimeException("Could not store file " + originalName, e);
        }
    }
    
    @Override
    public Resource loadFileAsResource(UUID fileId) {
        FileMetadata metadata = fileMetadata.get(fileId);
        if (metadata == null) {
            throw new ResourceNotFoundException("File", fileId);
        }
        
        String extension = getExtension(metadata.originalName());
        String storedName = fileId.toString() + (extension.isEmpty() ? "" : "." + extension);
        
        try {
            Path filePath = config.getUploadPath().resolve(storedName).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("File", fileId);
            }
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("File", fileId);
        }
    }
    
    @Override
    public String getContentType(UUID fileId) {
        FileMetadata metadata = fileMetadata.get(fileId);
        return metadata != null ? metadata.contentType() : "application/octet-stream";
    }
    
    private String getExtension(String filename) {
        int lastDot = filename.lastIndexOf('.');
        return lastDot > 0 ? filename.substring(lastDot + 1) : "";
    }
}
