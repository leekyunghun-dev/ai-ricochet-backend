package com.cakecafe.domain;

import java.time.LocalDateTime;

/**
 * 회원 도메인 모델
 *
 * - members 테이블과 매핑되는 엔티티 클래스
 * - MyBatis의 camelCase 자동 변환을 활용하여 snake_case 컬럼과 매핑
 */
public class Member {

    /** 회원 고유 ID (AUTO_INCREMENT) */
    private Long id;

    /** 이름 */
    private String name;

    /** 이메일 (UNIQUE) */
    private String email;

    /** 비밀번호 (BCrypt 암호화 저장) */
    private String password;

    /** 전화번호 */
    private String phone;

    /** 국적 */
    private String nationality;

    /** 좋아하는 K-pop 가수 */
    private String favoriteArtist;

    /** 서비스 이용약관 동의 (필수, 0: 미동의, 1: 동의) */
    private Boolean agreedTos;

    /** 개인정보 수집 동의 (필수, 0: 미동의, 1: 동의) */
    private Boolean agreedTerms;

    /** 마케팅 수신 동의 (선택, 0: 미동의, 1: 동의) */
    private Boolean agreedMarketing;

    /** 이메일 인증 여부 (false: 미인증, true: 인증완료) */
    private Boolean emailVerified;

    /** UTM 파라미터 - 유입 소스 (예: qr, facebook, instagram) */
    private String utmSource;

    /** UTM 파라미터 - 매체 (예: social, email, banner) */
    private String utmMedium;

    /** UTM 파라미터 - 캠페인명 (예: bts_concert_2026) */
    private String utmCampaign;

    /** UTM 파라미터 - 콘텐츠 식별자 */
    private String utmContent;

    /** 가입일시 */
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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getFavoriteArtist() {
        return favoriteArtist;
    }

    public void setFavoriteArtist(String favoriteArtist) {
        this.favoriteArtist = favoriteArtist;
    }

    public Boolean getAgreedTos() {
        return agreedTos;
    }

    public void setAgreedTos(Boolean agreedTos) {
        this.agreedTos = agreedTos;
    }

    public Boolean getAgreedTerms() {
        return agreedTerms;
    }

    public void setAgreedTerms(Boolean agreedTerms) {
        this.agreedTerms = agreedTerms;
    }

    public Boolean getAgreedMarketing() {
        return agreedMarketing;
    }

    public void setAgreedMarketing(Boolean agreedMarketing) {
        this.agreedMarketing = agreedMarketing;
    }

    public Boolean getEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(Boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public String getUtmSource() {
        return utmSource;
    }

    public void setUtmSource(String utmSource) {
        this.utmSource = utmSource;
    }

    public String getUtmMedium() {
        return utmMedium;
    }

    public void setUtmMedium(String utmMedium) {
        this.utmMedium = utmMedium;
    }

    public String getUtmCampaign() {
        return utmCampaign;
    }

    public void setUtmCampaign(String utmCampaign) {
        this.utmCampaign = utmCampaign;
    }

    public String getUtmContent() {
        return utmContent;
    }

    public void setUtmContent(String utmContent) {
        this.utmContent = utmContent;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
