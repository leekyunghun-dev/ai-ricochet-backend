package com.bts.marketing.repository;

import com.bts.marketing.domain.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 회원 리포지토리 (MyBatis Mapper 인터페이스)
 *
 * - MemberMapper.xml 과 매핑되어 SQL 실행
 * - @Mapper 어노테이션으로 MyBatis에 자동 등록
 */
@Mapper
public interface MemberRepository {

    /**
     * 회원 정보를 데이터베이스에 저장
     *
     * @param member 저장할 회원 도메인 객체
     */
    void insertMember(Member member);

    /**
     * 이메일로 회원 조회
     *
     * @param email 조회할 이메일 주소
     * @return 해당 이메일의 회원 정보, 없으면 null
     */
    Member findByEmail(@Param("email") String email);

    /**
     * 이메일 중복 존재 여부 확인
     *
     * @param email 확인할 이메일 주소
     * @return 존재하면 true, 없으면 false
     */
    boolean existsByEmail(@Param("email") String email);

    /**
     * 이메일 인증 완료 처리 (email_verified = true)
     *
     * @param email 인증 완료된 이메일
     */
    void updateEmailVerified(@Param("email") String email);
}
