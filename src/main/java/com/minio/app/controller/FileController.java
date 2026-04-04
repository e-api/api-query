package com.minio.app.controller;

import com.minio.app.dto.*;
import com.minio.app.service.FileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private static final Logger logger = LoggerFactory.getLogger(FileController.class);
    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        logger.debug("Health check request received");
        Map<String, String> response = new HashMap<>();
        response.put("status", "healthy");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file) {
        String userId = "system";
        String fileName = file.getOriginalFilename();
        long fileSize = file.getSize();
        
        logger.info("[ACCESS LOG] User: {} | Action: UPLOAD | File: {} | Size: {} bytes", userId, fileName, fileSize);
        
        try {
            UploadResponse response = fileService.uploadFile(file, userId);
            logger.info("[SUCCESS] File uploaded: {} -> {}", fileName, response.getFile().getObjectName());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("[ERROR] Upload failed for user: {} | File: {} | Error: {}", userId, fileName, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/upload/multipart")
    public ResponseEntity<?> initiateMultipartUpload(@RequestBody MultipartUploadRequest request) {
        String userId = "system";
        logger.info("[ACCESS LOG] User: {} | Action: MULTIPART_INIT | File: {} | Total Size: {} | Part Size: {}", 
                   userId, request.getFileName(), request.getTotalSize(), request.getPartSize());
        
        try {
            MultipartUploadResponse response = fileService.initiateMultipartUpload(request);
            logger.info("[SUCCESS] Multipart upload initiated: {} (parts: {})", request.getFileName(), response.getTotalParts());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("[ERROR] Multipart init failed for user: {} | File: {} | Error: {}", userId, request.getFileName(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/upload/complete/{objectName}")
    public ResponseEntity<?> completeMultipartUpload(
            @PathVariable String objectName,
            @RequestBody CompleteMultipartUploadRequest request) {
        String userId = "system";
        logger.info("[ACCESS LOG] User: {} | Action: MULTIPART_COMPLETE | Object: {} | Parts: {}", 
                   userId, objectName, request.getParts().size());
        
        try {
            FileDTO response = fileService.completeMultipartUpload(objectName, request, userId);
            logger.info("[SUCCESS] Multipart upload completed: {}", objectName);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("[ERROR] Multipart complete failed for user: {} | Object: {} | Error: {}", userId, objectName, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/presigned")
    public ResponseEntity<?> generatePresignedUrl(@RequestBody PresignedURLRequest request) {
        String userId = "system";
        String method = request.getMethod() != null ? request.getMethod() : "GET";
        int expiry = request.getExpiry() != null ? request.getExpiry() : 3600;
        
        logger.info("[ACCESS LOG] User: {} | Action: PRESIGNED_URL | Object: {} | Method: {} | Expiry: {} sec", 
                   userId, request.getObjectName(), method, expiry);
        
        try {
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
            logger.info("[SUCCESS] Presigned URL generated for: {}", request.getObjectName());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("[ERROR] Presigned URL failed for user: {} | Object: {} | Error: {}", userId, request.getObjectName(), e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/presigned/upload/{objectName}")
    public ResponseEntity<?> generatePresignedUploadUrl(@PathVariable String objectName) {
        String userId = "system";
        logger.info("[ACCESS LOG] User: {} | Action: PRESIGNED_UPLOAD_URL | Object: {}", userId, objectName);
        
        try {
            String url = fileService.generatePresignedUploadUrl(objectName);
            PresignedURLResponse response = PresignedURLResponse.builder()
                    .url(url)
                    .expiry(java.time.LocalDateTime.now().plusMinutes(15))
                    .build();
            logger.info("[SUCCESS] Presigned upload URL generated: {}", objectName);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("[ERROR] Presigned upload URL failed for user: {} | Object: {} | Error: {}", userId, objectName, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/download/{objectName}")
    public ResponseEntity<?> downloadFile(@PathVariable String objectName) {
        String userId = "system";
        logger.info("[ACCESS LOG] User: {} | Action: DOWNLOAD | Object: {}", userId, objectName);
        
        try {
            String url = fileService.generatePresignedDownloadUrl(objectName);
            PresignedURLResponse response = PresignedURLResponse.builder()
                    .url(url)
                    .expiry(java.time.LocalDateTime.now().plusHours(1))
                    .build();
            logger.info("[SUCCESS] Download URL generated: {}", objectName);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("[ERROR] Download failed for user: {} | Object: {} | Error: {}", userId, objectName, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/files/{id}")
    public ResponseEntity<?> getFile(@PathVariable Long id) {
        String userId = "system";
        logger.info("[ACCESS LOG] User: {} | Action: GET_FILE_INFO | ID: {}", userId, id);
        
        try {
            FileDTO response = fileService.getFile(id);
            logger.info("[SUCCESS] File info retrieved: {} ({})", response.getObjectName(), id);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("[ERROR] Get file failed for user: {} | ID: {} | Error: {}", userId, id, e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/files")
    public ResponseEntity<?> listFiles() {
        String userId = "system";
        logger.info("[ACCESS LOG] User: {} | Action: LIST_FILES", userId);
        
        try {
            List<FileDTO> response = fileService.listFiles();
            logger.info("[SUCCESS] Listed {} files", response.size());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("[ERROR] List files failed for user: {} | Error: {}", userId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/files/{objectName}")
    public ResponseEntity<?> deleteFile(@PathVariable String objectName) {
        String userId = "system";
        logger.info("[ACCESS LOG] User: {} | Action: DELETE | Object: {}", userId, objectName);
        
        try {
            fileService.deleteFile(objectName);
            Map<String, String> response = new HashMap<>();
            response.put("message", "File deleted successfully");
            logger.info("[SUCCESS] File deleted: {}", objectName);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("[ERROR] Delete failed for user: {} | Object: {} | Error: {}", userId, objectName, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
