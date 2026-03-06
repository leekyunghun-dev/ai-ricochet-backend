package com.cakecafe.controller;

import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Locale;

@Controller
public class AboutController {

    @GetMapping("/about")
    public String about(Model model) {
        Locale locale = LocaleContextHolder.getLocale();
        String content = "";
        try {
            // Read the file with UTF-8 encoding
            byte[] encoded = Files.readAllBytes(Paths.get("aboutcake.txt"));
            content = new String(encoded, "UTF-8");
            
            // Split content into Korean and English blocks
            // Assuming "1.About CAKE" as the separator for the English part
            String[] langParts = content.split("(?i)1\\.About CAKE");
            
            String targetPart = "";
            if (langParts.length >= 2) {
                // 한국어(ko)인 경우에만 첫 번째 파트(한국어) 사용
                // 그 외 모든 언어(en, ja, zh 등)는 두 번째 파트(영어) 사용
                if ("ko".equals(locale.getLanguage())) {
                    targetPart = langParts[0].trim();
                } else {
                    targetPart = "1.About CAKE\n" + langParts[1].trim();
                }
            } else {
                targetPart = content.trim();
            }
            
            // Split the target block into Section 1 and Section 2 based on "2."
            String[] sections = targetPart.split("(?m)^2\\.");
            if (sections.length >= 2) {
                // Section 1
                String section1 = sections[0].trim();
                String[] s1Lines = section1.split("\\n", 2);
                model.addAttribute("section1Title", s1Lines[0].replace("1.", "").trim());
                model.addAttribute("section1Content", s1Lines.length > 1 ? s1Lines[1].trim() : "");
                
                // Section 2
                String section2 = sections[1].trim();
                String[] s2Lines = section2.split("\\n", 2);
                // Clean up any unnecessary "About" prefix in the title for a cleaner look
                model.addAttribute("section2Title", s2Lines[0].replace("About", "").trim());
                model.addAttribute("section2Content", s2Lines.length > 1 ? s2Lines[1].trim() : "");
            } else {
                model.addAttribute("section1Title", "CAKE");
                model.addAttribute("section1Content", targetPart);
            }
            
        } catch (IOException e) {
            model.addAttribute("section1Title", "Error");
            model.addAttribute("section1Content", "Content file not found.");
        }
        
        return "about";
    }
}
