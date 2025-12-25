package com.example.xmlprocessor.controller;

import com.example.xmlprocessor.service.XmlProcessingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api")
public class XmlUploadController {

    @Autowired
    private XmlProcessingService xmlService;

    @PostMapping("/upload")
    public ResponseEntity<?> uploadXml(@RequestParam("file") MultipartFile file,
                                       @RequestParam(value = "userIp", required = false) String userIp) {
        if (!file.getOriginalFilename().endsWith(".xml")) {
            return ResponseEntity.badRequest().body("Файл должен быть XML");
        }

        try {
            String result = xmlService.processXml(
                    file.getInputStream(),
                    file.getOriginalFilename(),
                    file.getSize(),
                    userIp != null ? userIp : "unknown"
            );
            return ResponseEntity.ok(result);
        } catch (IOException e) {
            return ResponseEntity.status(500).body("Ошибка чтения файла: " + e.getMessage());
        }
    }
}