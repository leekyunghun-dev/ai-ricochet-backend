package com.cakecafe.service;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.cakecafe.domain.EmailVerification;
import com.cakecafe.repository.EmailVerificationRepository;
import com.cakecafe.repository.MemberRepository;

import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

/**
 * 이메일 인증 서비스 (매직 링크 방식)
 *
 * 동작 흐름:
 * 1. 가입 완료 후 UUID 토큰 생성 → DB 저장
 * 2. 매직 링크 이메일 발송 (개발: 콘솔 로그 / 운영: 실제 SMTP)
 * 3. 링크 클릭 시 토큰 검증 → 회원 email_verified = true 업데이트
 */
@Service
@Transactional(readOnly = true)
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final EmailVerificationRepository emailVerificationRepository;
    private final MemberRepository memberRepository;
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final MessageSource messageSource;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.email-verify.token-expiry-minutes:30}")
    private int tokenExpiryMinutes;

    @Value("${app.email-verify.dev-mode:true}")
    private boolean devMode;

    public EmailService(EmailVerificationRepository emailVerificationRepository,
            MemberRepository memberRepository,
            JavaMailSender mailSender,
            TemplateEngine templateEngine,
            MessageSource messageSource) {
        this.emailVerificationRepository = emailVerificationRepository;
        this.memberRepository = memberRepository;
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.messageSource = messageSource;
    }

    /**
     * 매직 링크 발송
     *
     * @param email  가입 이메일
     * @param locale 사용자의 현재 언어 설정
     * @return 생성된 토큰 (테스트 목적)
     */
    @Transactional
    public String sendMagicLink(String email, Locale locale) {
        // 기존 미사용 토큰 전부 무효화 (재발송 시 이전 링크 차단)
        emailVerificationRepository.invalidateByEmail(email);

        // UUID 기반 토큰 생성
        String token = UUID.randomUUID().toString().replace("-", "");

        // DB 저장
        EmailVerification verification = new EmailVerification();
        verification.setEmail(email);
        verification.setToken(token);
        verification.setExpiresAt(LocalDateTime.now().plusMinutes(tokenExpiryMinutes));
        emailVerificationRepository.insertToken(verification);

        // 매직 링크 URL 조합
        String magicLink = baseUrl + "/register/verify?token=" + token;

        if (devMode) {
            // ── 개발 모드: 콘솔 출력 ──────────────────────────────────
            log.info("\n\n===========================================================");
            log.info("  [개발 모드] 이메일 인증 매직 링크 (실제 발송 없음)");
            log.info("  대상 이메일 : {}", email);
            log.info("  인증 링크   : {}", magicLink);
            log.info("  만료 시간   : {}분 후", tokenExpiryMinutes);
            log.info("===========================================================\n");
        } else {
            // ── 운영 모드: 실제 SMTP 발송 ────────────────────────────
            // JavaMailSender를 사용하려면 application.yml의 spring.mail 설정을 완성하고,
            // app.email-verify.dev-mode=false 로 변경하세요.
            sendActualEmail(email, magicLink, locale);
        }

        return token;
    }

    /**
     * 토큰 정보 단순 조회
     */
    public EmailVerification getVerificationByToken(String token) {
        if (token == null || token.isBlank()) return null;
        return emailVerificationRepository.findByToken(token);
    }

    /**
     * 매직 링크 토큰 검증 및 계정 활성화
     *
     * @param token URL에서 전달받은 토큰
     * @return 인증된 이메일 (성공 시), null (실패 시)
     */
    @Transactional
    public String verifyToken(String token) {
        if (token == null || token.isBlank())
            return null;

        EmailVerification v = emailVerificationRepository.findByToken(token);
        if (v == null) {
            log.warn("인증 실패: 존재하지 않는 토큰 - {}", token);
            return null;
        }
        if (!v.isValid()) {
            log.warn("인증 실패: 만료 또는 사용된 토큰 - email={}, used={}, expiresAt={}",
                    v.getEmail(), v.getUsed(), v.getExpiresAt());
            return null;
        }

        // 토큰 사용 처리
        emailVerificationRepository.markUsed(v.getId());
        // 회원 이메일 인증 완료
        memberRepository.updateEmailVerified(v.getEmail());

        log.info("이메일 인증 완료 - email: {}", v.getEmail());
        return v.getEmail();
    }

    /**
     * 운영 환경용 실제 이메일 발송 메서드
     * (JavaMailSender 주입 & application.yml SMTP 설정 완료 후 활성화)
     */
    private void sendActualEmail(String toEmail, String magicLink, Locale locale) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setFrom(new InternetAddress("no-reply@cakecafe.space", "cakecafe", "UTF-8"));
            helper.setTo(toEmail);

            // 다국어 메시지 키를 통해 제목 설정
            String subject = messageSource.getMessage("email.verify.subject", null, "[CakeCafe] 이메일 인증을 완료해주세요",
                    locale);
            helper.setSubject(subject);

            Context context = new Context(locale);
            context.setVariable("magicLink", magicLink);
            context.setVariable("expiryMinutes", tokenExpiryMinutes);
            context.setVariable("toEmail", toEmail);

            String html = templateEngine.process("email/verification", context);
            helper.setText(html, true);

            mailSender.send(message);
        } catch (Exception e) {
            log.error("이메일 발송 실패: {}", e.getMessage());
            log.warn("이메일 발송 중 오류가 발생했습니다.");
        }
    }
}
