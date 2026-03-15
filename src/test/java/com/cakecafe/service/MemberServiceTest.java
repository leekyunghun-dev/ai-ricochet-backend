package com.cakecafe.service;

import com.cakecafe.domain.Member;
import com.cakecafe.dto.MemberRegisterRequest;
import com.cakecafe.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class MemberServiceTest {

    private MemberService memberService;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        memberService = new MemberService(memberRepository, passwordEncoder);
    }

    @Test
    @DisplayName("국가 코드와 전화번호가 결합되어 저장되는지 테스트")
    void registerPhoneConcatenationTest() {
        // given
        MemberRegisterRequest request = new MemberRegisterRequest();
        request.setName("Test User");
        request.setEmail("test@example.com");
        request.setPassword("password123");
        request.setCountryCode("+82");
        request.setPhone("1012345678");
        request.setNationality("Korea");
        request.setFavoriteArtist("BTS");

        when(memberRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        // when
        memberService.register(request);

        // then
        verify(memberRepository).insertMember(argThat(member -> 
            "+821012345678".equals(member.getPhone()) &&
            "Korea".equals(member.getNationality()) &&
            "BTS".equals(member.getFavoriteArtist())
        ));
    }

    @Test
    @DisplayName("전화번호가 이미 +로 시작하는 경우 국가 코드를 중복 결합하지 않는지 테스트")
    void registerPhoneNoDoublePlusTest() {
        // given
        MemberRegisterRequest request = new MemberRegisterRequest();
        request.setName("Test User");
        request.setEmail("test2@example.com");
        request.setPassword("password123");
        request.setCountryCode("+82");
        request.setPhone("+821012345678");

        when(memberRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        // when
        memberService.register(request);

        // then
        verify(memberRepository).insertMember(argThat(member -> 
            "+821012345678".equals(member.getPhone())
        ));
    }

    @Test
    @DisplayName("전화번호가 비어있는 경우 null로 저장되는지 테스트")
    void registerOptionalPhoneTest() {
        // given
        MemberRegisterRequest request = new MemberRegisterRequest();
        request.setName("Test User");
        request.setEmail("test3@example.com");
        request.setPassword("password123");
        request.setCountryCode("+82");
        request.setPhone(""); // 빈 값

        when(memberRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");

        // when
        memberService.register(request);

        // then
        verify(memberRepository).insertMember(argThat(member -> 
            member.getPhone() == null
        ));
    }
}
