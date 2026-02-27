package com.cakecafe.controller;

import com.cakecafe.domain.EmailVerification;
import com.cakecafe.domain.Member;
import com.cakecafe.dto.MemberRegisterRequest;
import com.cakecafe.service.EmailService;
import com.cakecafe.service.MemberService;
import com.cakecafe.constant.CountryData;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

/**
 * 회원 컨트롤러
 *
 * 매직 링크 이메일 인증 플로우:
 * 1. GET /register → 가입 폼
 * 2. POST /register → 가입 처리 → 매직 링크 발송 → /register/pending 리다이렉트
 * 3. GET /register/pending → "이메일을 확인해주세요" 대기 페이지
 * 4. GET /register/verify → 토큰 검증 → 성공 시 /register/success
 * 5. GET /register/success → 최종 성공 페이지
 * 6. POST /api/resend-verification → 링크 재발송
 */
@Controller
public class MemberController {

    private static final Logger log = LoggerFactory.getLogger(MemberController.class);

    private final MemberService memberService;
    private final EmailService emailService;

    public MemberController(MemberService memberService, EmailService emailService) {
        this.memberService = memberService;
        this.emailService = emailService;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 1. 가입 폼 표시
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/register")
    public String registerForm(
            @RequestParam(value = "utm_source", required = false) String utmSource,
            @RequestParam(value = "utm_medium", required = false) String utmMedium,
            @RequestParam(value = "utm_campaign", required = false) String utmCampaign,
            @RequestParam(value = "utm_content", required = false) String utmContent,
            jakarta.servlet.http.HttpServletRequest request,
            Model model) {

        // CSRF 토큰 처리를 위해 세션 미리 생성 (Response Commit 후 세션 생성 시 오류 방지)
        request.getSession(true);

        MemberRegisterRequest memberRequest = new MemberRegisterRequest();
        memberRequest.setUtmSource(utmSource);
        memberRequest.setUtmMedium(utmMedium);
        memberRequest.setUtmCampaign(utmCampaign);
        memberRequest.setUtmContent(utmContent);
        memberRequest.setCountryCode("+82"); // 기본값 한국

        model.addAttribute("memberRegisterRequest", memberRequest);
        model.addAttribute("countries", CountryData.COUNTRIES);
        log.debug("회원가입 폼 표시 - utm_source: {}", utmSource);
        return "register";
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 2. 가입 처리 → 매직 링크 발송
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute MemberRegisterRequest memberRegisterRequest,
            BindingResult bindingResult,
            Locale locale,
            jakarta.servlet.http.HttpServletRequest request,
            RedirectAttributes redirectAttributes,
            Model model) {

        // CSRF 토큰 처리를 위해 세션 확인/생성
        request.getSession(true);

        // 비밀번호 확인 일치 검증
        if (memberRegisterRequest.getPassword() != null && memberRegisterRequest.getPasswordConfirm() != null
                && !memberRegisterRequest.getPassword().equals(memberRegisterRequest.getPasswordConfirm())) {
            bindingResult.rejectValue("passwordConfirm", "validation.password.mismatch");
        }

        // 개인정보 수집 동의 필수 체크
        if (memberRegisterRequest.getAgreedTerms() == null || !memberRegisterRequest.getAgreedTerms()) {
            bindingResult.rejectValue("agreedTerms", "validation.terms.required");
        }

        // 검증 실패
        if (bindingResult.hasErrors()) {
            log.debug("회원가입 폼 검증 실패: {}", bindingResult.getAllErrors());
            model.addAttribute("countries", CountryData.COUNTRIES);
            return "register";
        }

        try {
            // 회원 저장 (email_verified = false)
            memberService.register(memberRegisterRequest);

            // 매직 링크 이메일 발송
            emailService.sendMagicLink(memberRegisterRequest.getEmail(), locale);

            // 대기 페이지로 리다이렉트 (이메일 주소 전달)
            redirectAttributes.addFlashAttribute("pendingEmail", memberRegisterRequest.getEmail());
            return "redirect:/register/pending";

        } catch (IllegalArgumentException e) {
            bindingResult.rejectValue("email", "validation.email.duplicate");
            log.warn("회원가입 처리 실패: {}", e.getMessage());
            model.addAttribute("countries", CountryData.COUNTRIES);
            return "register";
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 3. 이메일 확인 대기 페이지
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/register/pending")
    public String registerPending(Model model) {
        // FlashAttribute로 전달된 이메일이 없으면 홈으로
        if (!model.containsAttribute("pendingEmail")) {
            return "redirect:/";
        }
        return "register-pending";
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 4. 매직 링크 토큰 검증 → 계정 활성화
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/register/verify")
    public String verifyEmail(
            @RequestParam(value = "token", required = false) String token,
            RedirectAttributes redirectAttributes,
            Model model) {

        // 1. 토큰으로 인증 정보 조회
        EmailVerification verification = emailService.getVerificationByToken(token);
        
        if (verification != null) {
            // 2. 이미 인증된 회원인지 체크
            com.cakecafe.domain.Member member = memberService.findByEmail(verification.getEmail());
            if (member != null && Boolean.TRUE.equals(member.getEmailVerified())) {
                model.addAttribute("alreadyVerified", true);
                return "register-pending"; // 이미 인증됨 안내
            }
        }

        // 3. 토큰 검증 및 인증 처리
        String verifiedEmail = emailService.verifyToken(token);

        if (verifiedEmail == null) {
            // 토큰 무효 (만료, 존재하지 않음)
            model.addAttribute("verifyError", true);
            return "register-pending"; // 오류 안내 + 재발송 옵션
        }

        // 인증 성공 → 성공 페이지로
        redirectAttributes.addFlashAttribute("verifiedEmail", verifiedEmail);
        return "redirect:/register/success";
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 5. 가입 완료 페이지
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/register/success")
    public String registerSuccess(Model model) {
        if (!model.containsAttribute("verifiedEmail")) {
            return "redirect:/";
        }
        return "signup-success";
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 6. 이메일 중복 확인 API (AJAX)
    // ──────────────────────────────────────────────────────────────────────────

    @GetMapping("/api/check-email")
    @ResponseBody
    public Map<String, Boolean> checkEmail(@RequestParam String email) {
        Map<String, Boolean> response = new HashMap<>();
        response.put("exists", memberService.isEmailExists(email));
        return response;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // 7. 매직 링크 재발송 API (AJAX)
    // ──────────────────────────────────────────────────────────────────────────

    @PostMapping("/api/resend-verification")
    @ResponseBody
    public Map<String, Object> resendVerification(@RequestParam String email, Locale locale) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (!memberService.isEmailExists(email)) {
                response.put("success", false);
                response.put("message", "존재하지 않는 이메일입니다.");
                return response;
            }
            emailService.sendMagicLink(email, locale);
            response.put("success", true);
            response.put("message", "인증 링크를 재발송했습니다.");
            log.info("매직 링크 재발송 - email: {}", email);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "재발송에 실패했습니다. 잠시 후 다시 시도해주세요.");
            log.error("매직 링크 재발송 실패 - email: {}, error: {}", email, e.getMessage());
        }
        return response;
    }
}
