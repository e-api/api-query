package com.minio.app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "*")
public class WelcomeController {

    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> welcome() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("service", "Replicate Query Data - MinIO & PostgreSQL API");
        response.put("version", "1.0.0");
        response.put("status", "operational");
        response.put("endpoints", Map.of(
            "health", "/api/v1/health",
            "list_files", "/api/v1/files",
            "upload", "/api/v1/upload",
            "get_file", "/api/v1/files/{id}",
            "delete_file", "/api/v1/files/{objectName}",
            "presigned_url", "/api/v1/presigned/*"
        ));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api")
    public ResponseEntity<Map<String, String>> apiRoot() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "API v1 endpoints at /api/v1/*");
        response.put("documentation", "See / for full endpoint list");
        return ResponseEntity.ok(response);
    }
}
