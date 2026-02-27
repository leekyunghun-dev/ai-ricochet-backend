package com.cakecafe.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 약관 및 정책 페이지 컨트롤러
 */
@Controller
public class PolicyController {

    @GetMapping("/privacy")
    public String privacy() {
        return "privacy"; // templates/privacy.html
    }

    @GetMapping("/marketing-policy")
    public String marketing() {
        return "marketing-policy"; // templates/marketing-policy.html
    }
}
