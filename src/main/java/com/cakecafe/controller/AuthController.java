package com.bts.marketing.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 인증 컨트롤러
 *
 * - 메인 페이지
 * - 로그인 페이지 (Spring Security 폼 로그인)
 * - 개인정보처리방침 페이지
 * - 마케팅 동의 안내 페이지
 */
@Controller
public class AuthController {

    /**
     * 메인 페이지
     *
     * - QR 스캔 후 최초 진입 페이지
     * - 로그인/회원가입 안내
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * 로그인 페이지
     *
     * - Spring Security의 커스텀 로그인 페이지
     * - 로그인 실패 시 에러 메시지 표시
     * - 회원가입 성공 후 성공 메시지 표시
     *
     * @param error 로그인 실패 여부
     * @param model 뷰 모델
     * @return 로그인 페이지 뷰
     */
    @GetMapping("/login")
    public String loginForm(
            @RequestParam(value = "error", required = false) String error,
            Model model) {
        if (error != null) {
            model.addAttribute("loginError", true);
        }
        return "login";
    }

    /**
     * 개인정보처리방침 페이지
     *
     * - 별도 URL: /privacy
     * - 수집 항목, 목적, 보유기간 내용 포함
     * - 다국어 지원 (messages 프로퍼티 활용)
     */
    @GetMapping("/privacy")
    public String privacy() {
        return "privacy";
    }

    /**
     * 마케팅 동의 안내 페이지
     *
     * - 별도 URL: /marketing
     * - 마케팅 수신 동의 항목 및 활용 방법 안내
     * - 다국어 지원 (messages 프로퍼티 활용)
     */
    @GetMapping("/marketing")
    public String marketing() {
        return "marketing";
    }
}
