package com.example.aop.annotation;

import java.lang.annotation.*;

/**
 * 권한 체크 커스텀 어노테이션
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CheckPermission {
    String value() default "";
}

// Aspect 구현
/*
@Aspect
@Component
@RequiredArgsConstructor
public class PermissionAspect {

    @Before("@annotation(checkPermission)")
    public void checkPermission(JoinPoint joinPoint, CheckPermission checkPermission) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String requiredPermission = checkPermission.value();

        if (!hasPermission(auth, requiredPermission)) {
            throw new AccessDeniedException("권한이 없습니다: " + requiredPermission);
        }
    }

    private boolean hasPermission(Authentication auth, String permission) {
        return auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(permission));
    }
}

// 사용 예제
@CheckPermission("ADMIN")
@DeleteMapping("/users/{id}")
public ApiResponse<Void> deleteUser(@PathVariable Long id) {
    userService.delete(id);
    return ApiResponse.success();
}
*/
