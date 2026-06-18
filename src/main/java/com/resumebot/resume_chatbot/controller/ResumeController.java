package com.resumebot.resume_chatbot.controller;

import com.resumebot.resume_chatbot.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ResumeController {

    @Autowired PDFExtractorService pdfService;
    @Autowired GroqService groqService;   // ← changed

    @PostMapping("/analyze")
    public Map<String, String> analyze(
            @RequestParam("resume") MultipartFile resume,
            @RequestParam("jobDescription") String jobDesc
    ) throws Exception {
        String text = pdfService.extractText(resume);
        String result = groqService.analyze(text, jobDesc);  // ← changed
        Map<String, String> map = new HashMap<>();
        map.put("analysis", result);
        return map;
    }
}