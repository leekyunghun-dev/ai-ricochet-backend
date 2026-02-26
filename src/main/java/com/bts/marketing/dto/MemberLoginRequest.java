package com.bts.marketing.dto;

/**
 * 로그인 요청 DTO
 *
 * - Spring Security의 폼 로그인에서 참고용으로 사용
 * - 실제 인증은 Spring Security가 처리
 */
public class MemberLoginRequest {

    /** 이메일 (로그인 ID로 사용) */
    private String email;

    /** 비밀번호 */
    private String password;

    // ====================================
    // Getters & Setters
    // ====================================

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
