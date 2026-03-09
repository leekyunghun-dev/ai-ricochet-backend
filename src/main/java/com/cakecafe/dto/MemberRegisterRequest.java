package com.cakecafe.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 회원가입 요청 DTO
 *
 * - 회원가입 폼 데이터를 바인딩하는 데이터 전송 객체
 * - Bean Validation을 통한 입력값 검증
 * - UTM 파라미터는 쿼리스트링에서 자동 파싱하여 hidden field로 전달
 */
public class MemberRegisterRequest {

    /** 이름 (필수) */
    @NotBlank(message = "{validation.name.required}")
    @Size(max = 100, message = "{validation.name.size}")
    private String name;

    /** 이메일 (필수, 이메일 형식) */
    @NotBlank(message = "{validation.email.required}")
    @Email(message = "{validation.email.format}")
    @Size(max = 200, message = "{validation.email.size}")
    private String email;

    /** 비밀번호 (필수, 최소 8자) */
    @NotBlank(message = "{validation.password.required}")
    @Size(min = 8, max = 100, message = "{validation.password.size}")
    private String password;

    /** 비밀번호 확인 */
    @NotBlank(message = "{validation.passwordConfirm.required}")
    private String passwordConfirm;

    /** 전화번호 국가 코드 (+82 등) */
    private String countryCode;

    /** 전화번호 */
    @Size(max = 20, message = "{validation.phone.size}")
    private String phone;

    /** 국적 */
    @Size(max = 50, message = "{validation.nationality.size}")
    private String nationality;

    /** 좋아하는 K-pop 가수 */
    @Size(max = 100, message = "{validation.artist.size}")
    private String favoriteArtist;

    /** 서비스 이용약관 동의 (필수) */
    @AssertTrue(message = "{validation.terms.required}")
    private Boolean agreedTos;

    /** 개인정보 수집 동의 (필수) */
    @AssertTrue(message = "{validation.terms.required}")
    private Boolean agreedTerms;

    /** 마케팅 수신 동의 (선택) */
    private Boolean agreedMarketing;

    /** UTM 파라미터 - 유입 소스 */
    private String utmSource;

    /** UTM 파라미터 - 매체 */
    private String utmMedium;

    /** UTM 파라미터 - 캠페인명 */
    private String utmCampaign;

    /** UTM 파라미터 - 콘텐츠 식별자 */
    private String utmContent;

    // ====================================
    // Getters & Setters
    // ====================================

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

    public String getPasswordConfirm() {
        return passwordConfirm;
    }

    public void setPasswordConfirm(String passwordConfirm) {
        this.passwordConfirm = passwordConfirm;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public void setCountryCode(String countryCode) {
        this.countryCode = countryCode;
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
}
