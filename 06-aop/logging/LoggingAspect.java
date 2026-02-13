package com.example.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;

/**
 * 로깅 AOP
 * 모든 Controller 메서드의 요청/응답을 로깅합니다.
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    /**
     * Controller의 모든 메서드 실행 시 로깅
     */
    @Around("execution(* com.example.controller..*(..))")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        // 요청 정보
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();

            log.info("========== Request ==========");
            log.info("URI: {} {}", request.getMethod(), request.getRequestURI());
            log.info("Class.Method: {}.{}",
                    joinPoint.getSignature().getDeclaringTypeName(),
                    joinPoint.getSignature().getName());
            log.info("Args: {}", Arrays.toString(joinPoint.getArgs()));
        }

        // 시작 시간
        long startTime = System.currentTimeMillis();

        // 메서드 실행
        Object result = joinPoint.proceed();

        // 종료 시간
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;

        log.info("========== Response ==========");
        log.info("Execution Time: {}ms", executionTime);
        log.info("Result: {}", result);
        log.info("==============================");

        return result;
    }
}
