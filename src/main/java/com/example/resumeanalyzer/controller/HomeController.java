package com.example.resumeanalyzer.controller;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "index";
    }

    @PostMapping("/upload")
    public String uploadFile(@RequestParam("file") MultipartFile file, Model model) {

        try {

            // Read PDF
            PDDocument document = PDDocument.load(file.getInputStream());
            PDFTextStripper stripper = new PDFTextStripper();

            String resumeText = stripper.getText(document);
            document.close();

            // Convert to lowercase and clean text
            resumeText = resumeText.toLowerCase()
                    .replaceAll("[^a-zA-Z0-9 ]", " ");

            // All available skills
            String[] allSkills = {
                    "java",
                    "spring boot",
                    "hibernate",
                    "sql",
                    "mysql",
                    "python",
                    "aws",
                    "docker",
                    "kubernetes",
                    "machine learning",
                    "html",
                    "css",
                    "javascript",
                    "react",
                    "node.js",
                    "git",
                    "rest api",
                    "mongodb",
                    "ai",
                    "cloud"
            };

            // Detect skills from resume
            List<String> detectedSkills = extractSkills(resumeText, allSkills);

            // Recommended role
            String recommendedRole = "No matching role found";

            // Required skills for selected role
            List<String> requiredSkills = new ArrayList<>();

            // Role matching logic
            if (detectedSkills.contains("java")) {

                recommendedRole = "Java Developer";

                requiredSkills = Arrays.asList(
                        "java",
                        "sql",
                        "spring boot"
                );

            } else if (detectedSkills.contains("machine learning")
                    || detectedSkills.contains("ai")) {

                recommendedRole = "AI Engineer";

                requiredSkills = Arrays.asList(
                        "machine learning",
                        "ai",
                        "python"
                );

            } else if (detectedSkills.contains("aws")
                    || detectedSkills.contains("cloud")) {

                recommendedRole = "Cloud Engineer";

                requiredSkills = Arrays.asList(
                        "aws",
                        "cloud",
                        "docker"
                );

            } else if (detectedSkills.contains("html")
                    || detectedSkills.contains("css")) {

                recommendedRole = "Frontend Developer";

                requiredSkills = Arrays.asList(
                        "html",
                        "css",
                        "javascript",
                        "react"
                );
            }

            // Matched and missing skills
            List<String> matchedSkills = new ArrayList<>();
            List<String> missingSkills = new ArrayList<>();

            for (String skill : requiredSkills) {

                if (detectedSkills.contains(skill)) {
                    matchedSkills.add(skill);
                } else {
                    missingSkills.add(skill);
                }
            }

            // Match percentage
            int matchPercentage = 0;

            if (!requiredSkills.isEmpty()) {
                matchPercentage =
                        (matchedSkills.size() * 100) / requiredSkills.size();
            }

            // Resume strength message
            String strengthMessage;

            if (matchPercentage >= 80) {
                strengthMessage = "Excellent Resume Match";
            } else if (matchPercentage >= 60) {
                strengthMessage = "Good Resume Match";
            } else if (matchPercentage >= 40) {
                strengthMessage = "Average Resume Match";
            } else {
                strengthMessage = "Needs Improvement";
            }

            // Send data to frontend
            model.addAttribute("skills", detectedSkills);
            model.addAttribute("matchedSkills", matchedSkills);
            model.addAttribute("missingSkills", missingSkills);
            model.addAttribute("matchPercentage", matchPercentage);
            model.addAttribute("strengthMessage", strengthMessage);
            model.addAttribute("recommendedRole", recommendedRole);

        } catch (Exception e) {

            System.out.println("Error while processing resume: "
                    + e.getMessage());
        }

        return "result";
    }

    // Skill extraction method
    private List<String> extractSkills(String resumeText, String[] skills) {

        List<String> detectedSkills = new ArrayList<>();

        for (String skill : skills) {

            if (resumeText.contains(skill)) {
                detectedSkills.add(skill);
            }
        }

        return detectedSkills;
    }
}