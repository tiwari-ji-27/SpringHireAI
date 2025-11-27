package com.cfs.ats_checker.controller;

import org.apache.tika.Tika;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/resume")
@CrossOrigin("*")
public class ResumeController {

    private final ChatClient chatClient;
    private final Tika tika = new Tika();

    public ResumeController(ChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    // Helper method to clean the JSON response from the AI
    private String cleanJson(String jsonString) {
        if (jsonString == null) {
            return "{}";
        }
        // Strip markdown code fences (```json or ``` at the start/end)
        String cleaned = jsonString.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7).trim(); // Remove "```json"
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3).trim(); // Remove "```"
        }

        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3).trim();
        }
        return cleaned;
    }


    @PostMapping("/analyzer")
    public Map<String, Object> analyzeResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jd") String jobDescription) throws Exception {

        // Extract text from uploaded file
        String resumeText = tika.parseToString(file.getInputStream());

        // Create the prompt for AI analysis
        String prompt = """
                You are an expert ATS analyzer. Compare the resume and job description.
                
                Resume:
                %s
                
                Job Description:
                %s
                
                Analyze this resume text:
                1. Extract key skills
                2. Rate overall resume quality (1-10)
                3. Suggest 3 improvements if not any improvement give motivating word
                
                Reply strictly and only in structured JSON format. Do not include any introductory or concluding text, comments, or markdown fences (like ```json).
                """.formatted(resumeText, jobDescription);

        // Call AI API
        String aiResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        // Clean the AI response to ensure it's valid JSON for the frontend
        String cleanedResponse = cleanJson(aiResponse);

        return Map.of("analysis", cleanedResponse);
    }

    @PostMapping("/ats-check")
    public Map<String, Object> checkATS(
            @RequestParam("file") MultipartFile file,
            @RequestParam("jd") String jobDescription) throws Exception {

        // Extract text from uploaded file
        String resumeText = tika.parseToString(file.getInputStream());

        // Create comprehensive ATS analysis prompt
        String prompt = """
                You are an expert ATS analyzer. Compare the resume and job description.
                
                Resume:
                %s
                
                Job Description:
                %s
                
                Provide detailed analysis including:
                1. "matchPercentage" (0-100)
                2. "missingKeywords" (list)
                3. "summary" (short paragraph)
                
                Reply strictly and only in structured JSON format. Do not include any introductory or concluding text, comments, or markdown fences (like ```json).
                """.formatted(resumeText, jobDescription);

        // Call AI API
        String aiResponse = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        // Clean the AI response to ensure it's valid JSON for the frontend
        String cleanedResponse = cleanJson(aiResponse);

        return Map.of("atsReport", cleanedResponse);
    }
}