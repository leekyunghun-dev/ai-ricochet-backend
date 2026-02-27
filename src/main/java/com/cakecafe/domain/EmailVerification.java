package com.cakecafe.domain;

import java.time.LocalDateTime;

/**
 * 이메일 인증 토큰 도메인 (매직 링크)
 *
 * - email_verifications 테이블과 매핑
 * - UUID 기반 보안 토큰으로 링크 위변조 방지
 * - 토큰 만료 시간 및 사용 여부로 재사용 차단
 */
public class EmailVerification {

    /** 토큰 고유 ID */
    private Long id;

    /** 인증 대상 이메일 */
    private String email;

    /** UUID 기반 보안 토큰 (URL-safe) */
    private String token;

    /** 토큰 만료 일시 */
    private LocalDateTime expiresAt;

    /** 사용 여부 (true: 이미 사용된 토큰) */
    private Boolean used;

    /** 발급 일시 */
    private LocalDateTime createdAt;

    // ====================================
    // Getters & Setters
    // ====================================

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public Boolean getUsed() {
        return used;
    }

    public void setUsed(Boolean used) {
        this.used = used;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** 토큰이 유효한지 확인 (만료되지 않고 미사용) */
    public boolean isValid() {
        return !Boolean.TRUE.equals(used)
                && expiresAt != null
                && LocalDateTime.now().isBefore(expiresAt);
    }
}
