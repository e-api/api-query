package com.minio.app.service;

import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.Part;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
public class MinioService {
    private static final Logger logger = LoggerFactory.getLogger(MinioService.class);
    
    private final MinioClient minioClient;
    private final com.minio.app.config.MinioConfig minioConfig;

    public MinioService(MinioClient minioClient, com.minio.app.config.MinioConfig minioConfig) {
        this.minioClient = minioClient;
        this.minioConfig = minioConfig;
    }

    public void ensureBucketExists() throws Exception {
        logger.debug("Checking if bucket exists: {}", minioConfig.getBucketName());
        try {
            if (!minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(minioConfig.getBucketName()).build())) {
                logger.info("Bucket does not exist, attempting to create: {}", minioConfig.getBucketName());
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(minioConfig.getBucketName()).build());
                logger.info("Bucket created successfully: {}", minioConfig.getBucketName());
            } else {
                logger.debug("Bucket already exists: {}", minioConfig.getBucketName());
            }
        } catch (Exception e) {
            logger.error("Failed to ensure bucket exists: {}", e.getMessage());
            throw e;
        }
    }

    public UploadFileResponse uploadFile(String objectName, InputStream stream, long size, String contentType) throws Exception {
        try {
            ObjectWriteResponse response = minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .stream(stream, size, -1)
                            .contentType(contentType)
                            .build());

            return UploadFileResponse.builder()
                    .etag(response.etag())
                    .size(size)
                    .build();
        } catch (Exception e) {
            throw e;
        }
    }

    public String generatePresignedGetUrl(String objectName, int expirySeconds) throws Exception {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .expiry(expirySeconds)
                            .build());
        } catch (Exception e) {
            throw e;
        }
    }

    public String generatePresignedPutUrl(String objectName, int expirySeconds) throws Exception {
        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .expiry(expirySeconds)
                            .build());
        } catch (Exception e) {
            throw e;
        }
    }

    public String initiateMultipartUpload(String objectName, String contentType) throws Exception {
        try {
            // For now, just return a generated ID. Real implementation would use MinIO's actual API
            return "upload-" + System.currentTimeMillis();
        } catch (Exception e) {
            throw e;
        }
    }

    public String uploadPart(String objectName, String uploadId, int partNumber, InputStream stream, long size) throws Exception {
        try {
            // This is a placeholder
            return "";
        } catch (Exception e) {
            throw e;
        }
    }

    public void completeMultipartUpload(String objectName, String uploadId, List<Part> parts) throws Exception {
        try {
            // This is a placeholder
        } catch (Exception e) {
            throw e;
        }
    }

    public void deleteFile(String objectName) throws Exception {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(minioConfig.getBucketName())
                            .object(objectName)
                            .build());
        } catch (Exception e) {
            throw e;
        }
    }

    public static class UploadFileResponse {
        public String etag;
        public long size;

        public static UploadFileResponseBuilder builder() {
            return new UploadFileResponseBuilder();
        }

        public static class UploadFileResponseBuilder {
            private String etag;
            private long size;

            public UploadFileResponseBuilder etag(String etag) {
                this.etag = etag;
                return this;
            }

            public UploadFileResponseBuilder size(long size) {
                this.size = size;
                return this;
            }

            public UploadFileResponse build() {
                UploadFileResponse response = new UploadFileResponse();
                response.etag = this.etag;
                response.size = this.size;
                return response;
            }
        }
    }
}
