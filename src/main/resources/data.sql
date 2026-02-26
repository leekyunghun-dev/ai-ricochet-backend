-- ============================================================
-- BTS 콘서트 마케팅 회원가입 사이트 - 샘플 데이터
-- 비밀번호는 모두 'Password1!' (BCrypt 암호화)
-- ============================================================

INSERT INTO members (name, email, password, phone, nationality, agreed_terms, agreed_marketing, utm_source, utm_medium, utm_campaign, utm_content) VALUES
('김아미', 'ami.kim@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '010-1234-5678', 'KR', 1, 1, 'qr', 'offline', 'bts_concert_2026', 'poster_a'),
('Sakura Tanaka', 'sakura@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+81-90-1234-5678', 'JP', 1, 0, 'instagram', 'social', 'bts_concert_2026', 'story_ad'),
('王小明', 'xiaoming@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', '+86-138-0000-1234', 'CN', 1, 1, 'weibo', 'social', 'bts_concert_2026', 'banner_cn');
