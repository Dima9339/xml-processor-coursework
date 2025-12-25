package com.example.xmlprocessor.repository;

import com.example.xmlprocessor.model.UploadLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UploadLogRepository extends JpaRepository<UploadLog, Long> {
    long countByStatus(String status);
}
