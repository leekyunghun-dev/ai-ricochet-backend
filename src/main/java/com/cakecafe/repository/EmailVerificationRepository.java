package com.bts.marketing.repository;

import com.bts.marketing.domain.EmailVerification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 이메일 인증 토큰 리포지토리 (MyBatis Mapper)
 *
 * - 매직 링크 토큰 CRUD 처리
 */
@Mapper
public interface EmailVerificationRepository {

    /**
     * 인증 토큰 저장
     */
    void insertToken(EmailVerification verification);

    /**
     * 토큰 문자열로 인증 정보 조회
     */
    EmailVerification findByToken(@Param("token") String token);

    /**
     * 토큰을 사용됨으로 표시
     */
    void markUsed(@Param("id") Long id);

    /**
     * 특정 이메일의 미사용 토큰 모두 무효화 (재발송 시 기존 링크 만료)
     */
    void invalidateByEmail(@Param("email") String email);
}
