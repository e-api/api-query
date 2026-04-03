package com.minio.app.repository;

import com.minio.app.model.FileRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FileRepository extends JpaRepository<FileRecord, Long> {
    Optional<FileRecord> findByObjectName(String objectName);
    List<FileRecord> findByUploadedBy(String uploadedBy);
    List<FileRecord> findAllByOrderByCreatedAtDesc();
    void deleteByObjectName(String objectName);
    boolean existsByObjectName(String objectName);
}
