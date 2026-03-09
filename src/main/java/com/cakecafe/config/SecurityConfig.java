package com.cakecafe.config;

import com.cakecafe.domain.Member;
import com.cakecafe.repository.MemberRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

/**
 * Spring Security 설정
 *
 * 이메일 미인증 회원은 로그인 시 accountEnabled=false 처리로 차단
 * → 로그인 실패 메시지에 "이메일 인증이 필요합니다" 안내
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * UserDetailsService: 이메일 인증 여부에 따라 계정 활성화/비활성화 처리
     */
    @Bean
    public UserDetailsService userDetailsService(MemberRepository memberRepository) {
        return email -> {
            Member member = memberRepository.findByEmail(email);
            if (member == null) {
                throw new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + email);
            }

            boolean enabled = Boolean.TRUE.equals(member.getEmailVerified());

            return User.builder()
                    .username(member.getEmail())
                    .password(member.getPassword())
                    .roles("USER")
                    .disabled(!enabled) // 이메일 미인증 시 비활성화
                    .build();
        };
    }

    /**
     * Security Filter Chain 설정
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // CSRF 토큰을 지연 로딩하지 않도록 설정 (Thymeleaf 세션 커밋 에러 방지)
        org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler requestHandler = new org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler();
        requestHandler.setCsrfRequestAttributeName(null);

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/about", "/register", "/register/pending", "/register/verify", "/register/success",
                                "/login", "/privacy", "/marketing-policy", "/terms",
                                "/payment/sample", "/reddot",
                                "/api/check-email", "/api/resend-verification",
                                "/css/**", "/js/**", "/img/**", "/images/**",
                                "/error", "/h2-console/**")
                        .permitAll()
                        .anyRequest().authenticated())
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .defaultSuccessUrl("/", true)
                        // 이메일 미인증 → disabled → DisabledException → error=disabled 파라미터
                        .failureHandler(customLoginFailureHandler())
                        .permitAll())
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll())
                // H2 콘솔 허용 (개발용)
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .csrf(csrf -> csrf
                        .csrfTokenRequestHandler(requestHandler)
                        .ignoringRequestMatchers("/h2-console/**", "/api/**"));

        return http.build();
    }

    /**
     * 로그인 실패 핸들러
     * - 이메일 미인증(disabled) 계정: error=email_not_verified
     * - 그 외 실패: error=true
     */
    @Bean
    public AuthenticationFailureHandler customLoginFailureHandler() {
        return (request, response, exception) -> {
            String errorParam;
            if (exception.getClass().getSimpleName().contains("Disabled")) {
                errorParam = "email_not_verified";
            } else {
                errorParam = "true";
            }
            response.sendRedirect(request.getContextPath() + "/login?error=" + errorParam);
        };
    }
}
