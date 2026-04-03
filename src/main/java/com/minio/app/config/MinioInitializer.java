package com.minio.app.config;

import com.minio.app.service.MinioService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MinioInitializer implements CommandLineRunner {
    private final MinioService minioService;

    public MinioInitializer(MinioService minioService) {
        this.minioService = minioService;
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            minioService.ensureBucketExists();
        } catch (Exception e) {
            // Silently fail - MinIO may not be running in development
            System.out.println("[WARNING] MinIO bucket initialization failed: " + e.getMessage());
            System.out.println("[INFO] Application will continue without MinIO. Make sure MinIO is running when you use file operations.");
        }
    }
}
