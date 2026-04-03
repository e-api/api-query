package com.minio.app.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.context.annotation.Configuration;

/**
 * Loads environment variables from .env file into System properties
 * This runs during class loading to ensure variables are available early
 */
@Configuration
public class EnvironmentConfig {

    static {
        try {
            // Load .env file early from current working directory
            Dotenv dotenv = Dotenv.configure()
                    .directory(".")
                    .filename(".env")
                    .ignoreIfMissing()
                    .load();

            // Copy all environment variables to system properties
            dotenv.entries().forEach(entry -> {
                if (System.getProperty(entry.getKey()) == null) {
                    System.setProperty(entry.getKey(), entry.getValue());
                }
            });
            
            System.out.println("[INFO] Environment variables loaded from .env file");
        } catch (Exception e) {
            System.out.println("[WARN] Could not load .env file: " + e.getMessage());
        }
    }
}
