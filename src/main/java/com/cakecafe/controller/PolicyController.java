package com.cakecafe.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * 약관 및 정책 페이지 컨트롤러
 */
@Controller
public class PolicyController {

    @Autowired
    private ResourceLoader resourceLoader;

    @GetMapping("/privacy")
    public String privacy(Locale locale, Model model) {
        model.addAttribute("policyContent", readLegalFile("privacy-consent", locale));
        return "privacy";
    }

    @GetMapping("/marketing-policy")
    public String marketing(Locale locale, Model model) {
        model.addAttribute("policyContent", readLegalFile("marketing-consent", locale));
        return "marketing-policy";
    }

    @GetMapping("/terms")
    public String terms(Locale locale, Model model) {
        model.addAttribute("policyContent", readLegalFile("terms-of-service", locale));
        return "terms-of-service";
    }

    private String readLegalFile(String fileName, Locale locale) {
        String lang = locale.getLanguage();
        // 지원하는 언어가 아니면 영어(en)를 기본값으로 사용
        if (!isSupported(lang)) {
            lang = "en";
        }

        String path = "classpath:legal/" + fileName + "_" + lang + ".html";
        Resource resource = resourceLoader.getResource(path);

        try {
            if (resource.exists()) {
                return StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
            } else {
                // 언어별 파일이 없으면 기본 파일 시도
                Resource defaultResource = resourceLoader.getResource("classpath:legal/" + fileName + ".html");
                if (defaultResource.exists()) {
                    return StreamUtils.copyToString(defaultResource.getInputStream(), StandardCharsets.UTF_8);
                }
            }
        } catch (IOException e) {
            return "Content not available.";
        }
        return "Content not available.";
    }

    private boolean isSupported(String lang) {
        return "ko".equals(lang) || "en".equals(lang) || "ja".equals(lang) || "zh".equals(lang);
    }
}
