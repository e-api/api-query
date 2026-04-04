package com.minio.app.service;

import com.minio.app.dto.*;
import com.minio.app.model.FileRecord;
import com.minio.app.repository.FileRepository;
import io.minio.messages.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class FileService {
    private static final Logger logger = LoggerFactory.getLogger(FileService.class);
    private final FileRepository fileRepository;
    private final MinioService minioService;

    public FileService(FileRepository fileRepository, MinioService minioService) {
        this.fileRepository = fileRepository;
        this.minioService = minioService;
    }

    @Transactional
    public UploadResponse uploadFile(MultipartFile file, String userId) throws Exception {
        String objectName = generateObjectName(file.getOriginalFilename());
        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

        // Upload to MinIO
        MinioService.UploadFileResponse uploadResponse = minioService.uploadFile(
                objectName, 
                file.getInputStream(), 
                file.getSize(), 
                contentType);

        // Save metadata to database
        FileRecord fileRecord = FileRecord.builder()
                .objectName(objectName)
                .originalName(file.getOriginalFilename())
                .contentType(contentType)
                .size(file.getSize())
                .etag(uploadResponse.etag)
                .uploadedBy(userId)
                .build();

        fileRecord = fileRepository.save(fileRecord);

        return UploadResponse.builder()
                .file(convertToDTO(fileRecord))
                .build();
    }

    @Transactional
    public MultipartUploadResponse initiateMultipartUpload(MultipartUploadRequest request) throws Exception {
        String objectName = generateObjectName(request.getFileName());
        long partSize = request.getPartSize() > 0 ? request.getPartSize() : 5 * 1024 * 1024; // Default 5MB
        int totalParts = (int) ((request.getTotalSize() + partSize - 1) / partSize);
        String contentType = request.getContentType() != null ? request.getContentType() : "application/octet-stream";

        // Initiate multipart upload in MinIO
        String uploadId = minioService.initiateMultipartUpload(objectName, contentType);

        // Generate presigned URLs for each part
        List<String> presignedUrls = new ArrayList<>();
        for (int i = 1; i <= totalParts; i++) {
            String url = minioService.generatePresignedPutUrl(objectName, 15 * 60); // 15 minutes
            presignedUrls.add(url);
        }

        return MultipartUploadResponse.builder()
                .uploadId(uploadId)
                .partSize(partSize)
                .totalParts(totalParts)
                .presignedUrls(presignedUrls)
                .build();
    }

    @Transactional
    public FileDTO completeMultipartUpload(String objectName, CompleteMultipartUploadRequest request, String userId) throws Exception {
        List<Part> parts = request.getParts().stream()
                .map(p -> new Part(p.getPartNumber(), p.getEtag()))
                .collect(Collectors.toList());

        minioService.completeMultipartUpload(objectName, request.getUploadId(), parts);

        // Get file info and save to database
        // Note: You might need to call MinIO to get the final size and etag
        FileRecord fileRecord = FileRecord.builder()
                .objectName(objectName)
                .originalName(objectName.substring(objectName.lastIndexOf('-') + 1))
                .contentType("application/octet-stream")
                .size(0L) // This would need to be retrieved from MinIO
                .etag(request.getUploadId())
                .uploadedBy(userId)
                .build();

        fileRecord = fileRepository.save(fileRecord);

        return convertToDTO(fileRecord);
    }

    public String generatePresignedDownloadUrl(String objectName) throws Exception {
        if (!fileRepository.existsByObjectName(objectName)) {
            throw new IllegalArgumentException("File not found: " + objectName);
        }
        return minioService.generatePresignedGetUrl(objectName, 60 * 60); // 1 hour
    }

    public String generatePresignedUploadUrl(String objectName) throws Exception {
        return minioService.generatePresignedPutUrl(objectName, 15 * 60); // 15 minutes
    }

    @Transactional
    public void deleteFile(String objectName) throws Exception {
        FileRecord fileRecord = fileRepository.findByObjectName(objectName)
                .orElseThrow(() -> new IllegalArgumentException("File not found: " + objectName));

        minioService.deleteFile(objectName);
        fileRepository.deleteByObjectName(objectName);
    }

    public FileDTO getFile(Long id) {
        return fileRepository.findById(id)
                .map(this::convertToDTO)
                .orElseThrow(() -> new IllegalArgumentException("File not found: " + id));
    }

    public FileDTO getFileByObjectName(String objectName) {
        return fileRepository.findByObjectName(objectName)
                .map(this::convertToDTO)
                .orElseThrow(() -> new IllegalArgumentException("File not found: " + objectName));
    }

    public List<FileDTO> listFiles() {
        return fileRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<FileDTO> listFilesByUser(String userId) {
        return fileRepository.findByUploadedBy(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private FileDTO convertToDTO(FileRecord fileRecord) {
        return FileDTO.builder()
                .id(fileRecord.getId())
                .objectName(fileRecord.getObjectName())
                .originalName(fileRecord.getOriginalName())
                .contentType(fileRecord.getContentType())
                .size(fileRecord.getSize())
                .etag(fileRecord.getEtag())
                .uploadedBy(fileRecord.getUploadedBy())
                .createdAt(fileRecord.getCreatedAt())
                .updatedAt(fileRecord.getUpdatedAt())
                .build();
    }

    private String generateObjectName(String originalFilename) {
        return System.nanoTime() + "-" + originalFilename;
    }
}
