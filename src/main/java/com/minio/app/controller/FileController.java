package com.minio.app.controller;

import com.minio.app.dto.*;
import com.minio.app.service.FileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class FileController {
    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "healthy");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String userId = "system"; // In real app, get from authentication context
            UploadResponse response = fileService.uploadFile(file, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/upload/multipart")
    public ResponseEntity<?> initiateMultipartUpload(@RequestBody MultipartUploadRequest request) {
        try {
            MultipartUploadResponse response = fileService.initiateMultipartUpload(request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/upload/complete/{objectName}")
    public ResponseEntity<?> completeMultipartUpload(
            @PathVariable String objectName,
            @RequestBody CompleteMultipartUploadRequest request) {
        try {
            String userId = "system"; // In real app, get from authentication context
            FileDTO response = fileService.completeMultipartUpload(objectName, request, userId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/presigned")
    public ResponseEntity<?> generatePresignedUrl(@RequestBody PresignedURLRequest request) {
        try {
            String method = request.getMethod() != null ? request.getMethod() : "GET";
            int expiry = request.getExpiry() != null ? request.getExpiry() : 3600; // Default 1 hour

            String url;
            if ("PUT".equalsIgnoreCase(method)) {
                url = fileService.generatePresignedUploadUrl(request.getObjectName());
            } else {
                url = fileService.generatePresignedDownloadUrl(request.getObjectName());
            }

            PresignedURLResponse response = PresignedURLResponse.builder()
                    .url(url)
                    .expiry(java.time.LocalDateTime.now().plusSeconds(expiry))
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/presigned/upload/{objectName}")
    public ResponseEntity<?> generatePresignedUploadUrl(@PathVariable String objectName) {
        try {
            String url = fileService.generatePresignedUploadUrl(objectName);
            PresignedURLResponse response = PresignedURLResponse.builder()
                    .url(url)
                    .expiry(java.time.LocalDateTime.now().plusMinutes(15))
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/download/{objectName}")
    public ResponseEntity<?> downloadFile(@PathVariable String objectName) {
        try {
            String url = fileService.generatePresignedDownloadUrl(objectName);
            PresignedURLResponse response = PresignedURLResponse.builder()
                    .url(url)
                    .expiry(java.time.LocalDateTime.now().plusHours(1))
                    .build();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/files/{id}")
    public ResponseEntity<?> getFile(@PathVariable Long id) {
        try {
            FileDTO response = fileService.getFile(id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/files")
    public ResponseEntity<?> listFiles() {
        try {
            List<FileDTO> response = fileService.listFiles();
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/files/{objectName}")
    public ResponseEntity<?> deleteFile(@PathVariable String objectName) {
        try {
            fileService.deleteFile(objectName);
            Map<String, String> response = new HashMap<>();
            response.put("message", "File deleted successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
