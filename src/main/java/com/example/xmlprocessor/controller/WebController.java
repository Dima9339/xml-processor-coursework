package com.example.xmlprocessor.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/upload")
    public String showUploadForm() {
        return "upload";
    }

    @GetMapping("/home")
    public String redirectToHome() {
        return "redirect:/";
    }
}