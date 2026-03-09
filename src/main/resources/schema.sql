-- ============================================================
-- BTS 콘서트 마케팅 회원가입 사이트 - 테이블 스키마
-- MySQL 8.x 기준 / H2 호환
-- ============================================================

-- 기존 테이블 삭제 (개발 환경용)
DROP TABLE IF EXISTS email_verifications;
DROP TABLE IF EXISTS members;

-- 회원 테이블
CREATE TABLE members (
    id               BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT '회원 고유 ID',
    name             VARCHAR(100)    NOT NULL                    COMMENT '이름',
    email            VARCHAR(200)    NOT NULL UNIQUE             COMMENT '이메일 (로그인 ID)',
    password         VARCHAR(255)    NOT NULL                    COMMENT '비밀번호 (BCrypt 암호화)',
    phone            VARCHAR(20)                                 COMMENT '전화번호',
    nationality      VARCHAR(50)                                 COMMENT '국적',
    favorite_artist  VARCHAR(100)                                COMMENT '좋아하는 K-pop 가수',
    agreed_tos       TINYINT(1)      DEFAULT 0                   COMMENT '서비스 이용약관 동의 (0: 미동의, 1: 동의)',
    agreed_terms     TINYINT(1)      DEFAULT 0                   COMMENT '개인정보 수집 동의 (0: 미동의, 1: 동의)',
    agreed_marketing TINYINT(1)      DEFAULT 0                   COMMENT '마케팅 수신 동의 (0: 미동의, 1: 동의)',
    email_verified   TINYINT(1)      DEFAULT 0                   COMMENT '이메일 인증 여부 (0: 미인증, 1: 인증완료)',
    utm_source       VARCHAR(100)                                COMMENT 'UTM 소스 (예: qr, facebook)',
    utm_medium       VARCHAR(100)                                COMMENT 'UTM 매체 (예: social, email)',
    utm_campaign     VARCHAR(100)                                COMMENT 'UTM 캠페인 (예: bts_concert_2026)',
    utm_content      VARCHAR(100)                                COMMENT 'UTM 콘텐츠 식별자',
    created_at       DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '가입일시'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='회원 정보';

-- 이메일 인증 토큰 테이블 (매직 링크)
CREATE TABLE email_verifications (
    id         BIGINT          AUTO_INCREMENT PRIMARY KEY  COMMENT '인증 토큰 ID',
    email      VARCHAR(200)    NOT NULL                    COMMENT '인증 대상 이메일',
    token      VARCHAR(64)     NOT NULL UNIQUE             COMMENT 'UUID 기반 보안 토큰',
    expires_at DATETIME        NOT NULL                    COMMENT '토큰 만료 일시 (발급 후 30분)',
    used       TINYINT(1)      DEFAULT 0                   COMMENT '사용 여부 (0: 미사용, 1: 사용됨)',
    created_at DATETIME        DEFAULT CURRENT_TIMESTAMP   COMMENT '발급 일시'
);
