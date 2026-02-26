package com.bts.marketing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * BTS 콘서트 마케팅 회원가입 사이트 메인 애플리케이션 클래스
 * 
 * - Spring Boot 3.x 기반
 * - QR 코드를 통한 모바일 유입 사용자 대상
 * - 다국어 지원 (한국어, 영어, 일본어, 중국어 간체)
 */
@SpringBootApplication
public class CakeCafeeApplication {

    public static void main(String[] args) {
        SpringApplication.run(CakeCafeeApplication.class, args);
    }
}
