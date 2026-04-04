package com.minio.app.config;

import com.minio.app.service.MinioService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class MinioInitializer implements CommandLineRunner {
    private static final Logger logger = LoggerFactory.getLogger(MinioInitializer.class);
    private final MinioService minioService;

    public MinioInitializer(MinioService minioService) {
        this.minioService = minioService;
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("\n" +
                "=====================================================\n" +
                "  MinIO Bucket Initialization\n" +
                "=====================================================\n" +
                "  Attempting to connect to MinIO and verify bucket...\n");
        
        try {
            minioService.ensureBucketExists();
            logger.info("✓ MinIO bucket verified and ready for operations");
        } catch (io.minio.errors.ErrorResponseException e) {
            if (e.errorResponse().code().equals("Access Denied")) {
                logger.warn("\n" +
                        "=====================================================\n" +
                        "  ⚠️  MinIO Access Issue\n" +
                        "=====================================================\n" +
                        "  Credentials are loaded correctly, but user lacks\n" +
                        "  permission to: check bucket existence or create bucket\n" +
                        "\n" +
                        "  POSSIBLE CAUSES:\n" +
                        "  1. MinIO user has read-only permissions\n" +
                        "  2. Bucket policy doesn't allow bucket operations\n" +
                        "  3. User needs 's3:GetBucketLocation' and 's3:CreateBucket' permissions\n" +
                        "\n" +
                        "  RESOLUTION:\n" +
                        "  • Use an admin key with full bucket permissions\n" +
                        "  • OR manually create bucket and grant user permissions\n" +
                        "  • File operations will work if bucket already exists\n" +
                        "=====================================================\n");
                logger.info("Application will continue - file operations will work if bucket exists");
            } else {
                logger.warn("MinIO bucket initialization failed: {}", e.getMessage());
                logger.info("Application will continue without MinIO");
            }
        } catch (Exception e) {
            logger.warn("\n" +
                    "=====================================================\n" +
                    "  ⚠️  MinIO Connection Failed\n" +
                    "=====================================================\n" +
                    "  Error: {}\n" +
                    "  \n" +
                    "  POSSIBLE CAUSES:\n" +
                    "  1. MinIO server is not running\n" +
                    "  2. Wrong endpoint URL\n" +
                    "  3. Network connectivity issue\n" +
                    "  4. Invalid credentials\n" +
                    "\n" +
                    "  Make sure MinIO is running when you use file operations\n" +
                    "=====================================================\n", e.getMessage());
        }
    }
}
