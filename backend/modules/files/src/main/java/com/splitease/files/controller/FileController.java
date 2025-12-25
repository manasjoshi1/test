package com.splitease.files.controller;

import com.splitease.common.dto.ApiResponse;
import com.splitease.files.dto.FileDto;
import com.splitease.files.service.FileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Tag(name = "Files", description = "File upload and download endpoints")
public class FileController {
    
    private final FileStorageService fileStorageService;
    
    @PostMapping("/upload")
    @Operation(summary = "Upload a file")
    public ResponseEntity<ApiResponse<FileDto>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UUID userId) {
        FileDto fileDto = fileStorageService.storeFile(file, userId);
        return ResponseEntity.ok(ApiResponse.success(fileDto, "File uploaded successfully"));
    }
    
    @GetMapping("/{fileId}")
    @Operation(summary = "Download a file")
    public ResponseEntity<Resource> downloadFile(@PathVariable UUID fileId) {
        Resource resource = fileStorageService.loadFileAsResource(fileId);
        String contentType = fileStorageService.getContentType(fileId);
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }
}
