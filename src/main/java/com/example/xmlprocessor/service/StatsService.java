package com.example.xmlprocessor.service;

import com.example.xmlprocessor.model.Book;
import com.example.xmlprocessor.model.UploadLog;
import com.example.xmlprocessor.model.ValidationError;
import com.example.xmlprocessor.repository.BookRepository;
import com.example.xmlprocessor.repository.UploadLogRepository;
import com.example.xmlprocessor.repository.ValidationErrorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatsService {

    @Autowired
    private UploadLogRepository uploadLogRepository;

    @Autowired
    private ValidationErrorRepository validationErrorRepository;

    @Autowired
    private BookRepository bookRepository;

    public List<UploadLog> getRecentUploadLogs() {
        return uploadLogRepository.findAll();
    }

    public List<ValidationError> getRecentValidationErrors() {
        return validationErrorRepository.findAll();
    }

    public List<Book> getRecentBooks() {
        return bookRepository.findAll();
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUploads", uploadLogRepository.count());
        stats.put("successfulUploads", uploadLogRepository.countByStatus("SUCCESS"));
        stats.put("totalErrors", validationErrorRepository.count());
        stats.put("totalBooks", bookRepository.count());
        return stats;
    }
}