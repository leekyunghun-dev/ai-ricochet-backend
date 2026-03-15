package com.cakecafe.service;

import com.cakecafe.domain.Member;
import com.cakecafe.dto.MemberRegisterRequest;
import com.cakecafe.repository.MemberRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 회원 서비스
 *
 * - 회원가입 비즈니스 로직 처리
 * - BCrypt 비밀번호 암호화
 * - 이메일 중복 체크
 */
@Service
@Transactional(readOnly = true)
public class MemberService {

    private static final Logger log = LoggerFactory.getLogger(MemberService.class);

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 회원가입 처리 (이메일 미인증 상태로 저장)
     *
     * 1. 이메일 중복 확인
     * 2. 비밀번호 BCrypt 암호화
     * 3. DTO → 도메인 변환 (emailVerified=false)
     * 4. DB 저장
     *
     * @param request 회원가입 요청 DTO
     * @throws IllegalArgumentException 이메일이 이미 존재하는 경우
     */
    @Transactional
    public void register(MemberRegisterRequest request) {
        // 1. 이메일 중복 확인
        if (memberRepository.existsByEmail(request.getEmail())) {
            log.warn("회원가입 실패 - 이메일 중복: {}", request.getEmail());
            throw new IllegalArgumentException("이미 등록된 이메일입니다.");
        }

        // 2. 도메인 객체 생성 및 비밀번호 암호화
        Member member = new Member();
        member.setName(request.getName());
        member.setEmail(request.getEmail());
        member.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // 전화번호 + 국가코드 결합 (전화번호가 있을 때만 결합)
        String countryCode = request.getCountryCode() != null ? request.getCountryCode().trim() : "";
        String phoneNumber = request.getPhone() != null ? request.getPhone().trim() : "";
        
        if (!phoneNumber.isEmpty()) {
            if (phoneNumber.startsWith("+") || countryCode.isEmpty()) {
                member.setPhone(phoneNumber);
            } else {
                member.setPhone(countryCode + phoneNumber);
            }
        } else {
            member.setPhone(null); // 또는 "" (DB 설정에 따라)
        }

        member.setNationality(request.getNationality());
        member.setFavoriteArtist(request.getFavoriteArtist());
        member.setAgreedTos(request.getAgreedTos() != null ? request.getAgreedTos() : false);
        member.setAgreedTerms(request.getAgreedTerms() != null ? request.getAgreedTerms() : false);
        member.setAgreedMarketing(request.getAgreedMarketing() != null ? request.getAgreedMarketing() : false);
        member.setEmailVerified(false); // 이메일 인증 전: 미활성화

        // 3. UTM 파라미터 설정
        member.setUtmSource(request.getUtmSource());
        member.setUtmMedium(request.getUtmMedium());
        member.setUtmCampaign(request.getUtmCampaign());
        member.setUtmContent(request.getUtmContent());

        // 4. DB 저장
        memberRepository.insertMember(member);
        log.info("회원가입 완료 (이메일 미인증) - email: {}", member.getEmail());
    }

    /**
     * 이메일로 회원 조회
     */
    public Member findByEmail(String email) {
        return memberRepository.findByEmail(email);
    }

    /**
     * 이메일 중복 존재 여부 확인
     */
    public boolean isEmailExists(String email) {
        return memberRepository.existsByEmail(email);
    }
}
