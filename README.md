# BTS 콘서트 마케팅 회원가입 사이트

이 프로젝트는 BTS 콘서트 관광객을 위한 마케팅 사이트입니다. Spring Boot 3.x, MyBatis, Spring Security를 기반으로 구축되었습니다.

## 주요 기능
- 다국어 지원 (한국어, 영어, 일본어, 중국어 간체)
- 회원가입 및 로그인 (Spring Security + BCrypt)
- 개인정보 처리방침 및 마케팅 수신 동의
- 통합 결제 샘플 페이지 (토스페이먼츠)

## 기술 스택
- Java 17
- Spring Boot 3.2.5
- MyBatis 3.0.3
- MySQL 8.x (Main DB)
- H2 (Test DB)
- Thymeleaf

## 실행 방법

### 1. 데이터베이스 설정
- `src/main/resources/application.yml` 파일에서 MySQL 접속 정보를 확인하세요.
- 기본 데이터베이스 이름은 `wslipdb`입니다.

### 2. 애플리케이션 실행
```bash
./gradlew bootRun
```
애플리케이션이 실행되면 [http://localhost:8089](http://localhost:8089)에서 접속할 수 있습니다.

## 테스트 방법

### 자동화 테스트 실행
기본적으로 테스트는 H2 인메모리 데이터베이스를 사용하므로 추가 설정 없이 바로 실행 가능합니다.
```bash
./gradlew test
```

### 테스트 프로필 명시
```bash
./gradlew test -Dspring.profiles.active=test
```

## 디렉토리 구조
- `src/main/java`: 백엔드 소스 코드
- `src/main/resources`: 설정 파일, MyBatis 매퍼, 정적 리소스(CSS/JS), HTML 템플릿
- `src/test/java`: 테스트 코드
