package com.example.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * 성능 측정 AOP
 */
@Slf4j
@Aspect
@Component
public class PerformanceAspect {

    /**
     * Service 레이어 메서드 실행 시간 측정
     */
    @Around("execution(* com.example.service..*(..))")
    public Object measureExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();

        Object result = joinPoint.proceed();

        long executionTime = System.currentTimeMillis() - startTime;

        log.info("{}.{} executed in {}ms",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                executionTime);

        // 성능 임계값 초과 시 경고
        if (executionTime > 3000) {
            log.warn("SLOW QUERY DETECTED: {}ms", executionTime);
        }

        return result;
    }
}
