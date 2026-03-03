package com.cakecafe.config;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.util.Locale;

/**
 * Web MVC 설정
 *
 * - 다국어 지원을 위한 LocaleResolver 및 LocaleChangeInterceptor 설정
 * - 쿠키 기반 로케일 저장 (브라우저 재방문 시 언어 유지)
 * - URL 파라미터 ?lang=ko / ?lang=en / ?lang=ja / ?lang=zh 로 언어 변경
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 다국어 메시지 소스 설정
     */
    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename("classpath:messages/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setCacheSeconds(3600);
        return messageSource;
    }

    /**
     * 쿠키 기반 로케일 리졸버
     *
     * - 설정하지 않을 경우 브라우저의 Accept-Language 헤더를 따름 (브라우저 기본 언어)
     * - 쿠키명: lang
     * - 쿠키 유효기간: 30일
     */
    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver();
        resolver.setCookieName("lang");
        resolver.setCookieMaxAge(java.time.Duration.ofDays(30));
        // setDefaultLocale을 명시하지 않으면 브라우저 설정을 따릅니다.
        return resolver;
    }

    /**
     * 로케일 변경 인터셉터
     *
     * - URL 파라미터 "lang"으로 언어 변경
     * - 예: /register?lang=en → 영어로 전환
     * - 예: /login?lang=ja → 일본어로 전환
     */
    @Bean
    public LocaleChangeInterceptor localeChangeInterceptor() {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName("lang"); // ?lang=ko, ?lang=en, ?lang=ja, ?lang=zh
        return interceptor;
    }

    /**
     * 인터셉터 등록
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(localeChangeInterceptor());
    }
}
