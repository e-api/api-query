package com.minio.app.config;

import io.minio.MinioClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioConfig {
    private static final Logger logger = LoggerFactory.getLogger(MinioConfig.class);
    
    private String url;
    private String accessKey;
    private String secretKey;
    private String bucketName;
    private boolean useSsl;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getAccessKey() {
        return accessKey;
    }

    public void setAccessKey(String accessKey) {
        this.accessKey = accessKey;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    public boolean isUseSsl() {
        return useSsl;
    }

    public void setUseSsl(boolean useSsl) {
        this.useSsl = useSsl;
    }

    @Bean
    public MinioClient minioClient() {
        String endpoint = url;
        
        // MinIO client expects endpoint without protocol prefix
        if (endpoint != null) {
            // Remove https://, http:// if present
            endpoint = endpoint.replaceAll("^https?://", "").trim();
            // Remove trailing slashes
            endpoint = endpoint.replaceAll("/$", "").trim();
        }
        
        logger.info("MinIO Configuration:");
        logger.info("   Endpoint: {}", endpoint);
        logger.info("   Bucket: {}", bucketName);
        logger.info("   Access Key: {}", (accessKey != null && accessKey.length() > 0 ? "***" + accessKey.substring(Math.max(0, accessKey.length() - 4)) : "none"));
        logger.info("   SSL Enabled: {}", useSsl);
        
        return MinioClient.builder()
                .endpoint(endpoint)
                .credentials(accessKey, secretKey)
                .build();
    }
}
