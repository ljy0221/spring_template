package com.example.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * JPA Auditing 설정
 * 엔티티의 생성일시, 수정일시, 생성자, 수정자를 자동으로 관리합니다.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    /**
     * 현재 사용자 정보 제공자
     * Spring Security를 사용하는 경우 인증된 사용자 ID를 반환합니다.
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }

    /**
     * AuditorAware 구현체
     */
    static class AuditorAwareImpl implements AuditorAware<String> {

        @Override
        public Optional<String> getCurrentAuditor() {
            // Spring Security를 사용하는 경우
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.of("system");  // 인증되지 않은 경우 기본값
            }

            // 인증된 사용자의 username 반환
            String username = authentication.getName();

            // "anonymousUser"는 Spring Security의 기본 익명 사용자
            if ("anonymousUser".equals(username)) {
                return Optional.of("system");
            }

            return Optional.of(username);
        }
    }
}

/**
 * Spring Security를 사용하지 않는 경우
 * ThreadLocal이나 다른 방법으로 현재 사용자 정보를 관리할 수 있습니다.
 */
/*
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // ThreadLocal에서 사용자 정보 가져오기
            String currentUser = UserContext.getCurrentUser();
            return Optional.ofNullable(currentUser).or(() -> Optional.of("system"));
        };
    }
}

// UserContext 예시 (ThreadLocal 사용)
public class UserContext {
    private static final ThreadLocal<String> currentUser = new ThreadLocal<>();

    public static void setCurrentUser(String username) {
        currentUser.set(username);
    }

    public static String getCurrentUser() {
        return currentUser.get();
    }

    public static void clear() {
        currentUser.remove();
    }
}
*/
