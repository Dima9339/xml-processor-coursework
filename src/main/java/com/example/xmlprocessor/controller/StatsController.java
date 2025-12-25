package com.example.xmlprocessor.controller;

import com.example.xmlprocessor.model.Book;
import com.example.xmlprocessor.model.UploadLog;
import com.example.xmlprocessor.model.ValidationError;
import com.example.xmlprocessor.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private StatsService statsService;

    @GetMapping
    public String showStatsPage(Model model) {
        model.addAttribute("uploadLogs", statsService.getRecentUploadLogs());
        model.addAttribute("validationErrors", statsService.getRecentValidationErrors());
        model.addAttribute("books", statsService.getRecentBooks());
        model.addAttribute("stats", statsService.getStats());
        return "stats";
    }

    // API-эндпоинт для получения статистики
    @GetMapping("/api/stats")
    @ResponseBody
    public Map<String, Object> getStats() {
        return statsService.getStats();
    }

    // API-эндпоинт для получения загрузок
    @GetMapping("/api/logs")
    @ResponseBody
    public List<UploadLog> getUploadLogs() {
        return statsService.getRecentUploadLogs();
    }

    // API-эндпоинт для получения ошибок
    @GetMapping("/api/errors")
    @ResponseBody
    public List<ValidationError> getValidationErrors() {
        return statsService.getRecentValidationErrors();
    }

    // API-эндпоинт для получения книг
    @GetMapping("/api/books")
    @ResponseBody
    public List<Book> getBooks() {
        return statsService.getRecentBooks();
    }
}