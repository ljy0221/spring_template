# AOP (Aspect Oriented Programming)

공통 관심사를 모듈화한 AOP 템플릿입니다.

## 파일

- `logging/LoggingAspect.java` - 요청/응답 로깅
- `performance/PerformanceAspect.java` - 성능 측정
- `custom-annotations/CheckPermission.java` - 커스텀 어노테이션 예제

## 의존성

```gradle
implementation 'org.springframework.boot:spring-boot-starter-aop'
```

## 사용 예제

```java
// LoggingAspect는 자동으로 모든 Controller에 적용됩니다
@GetMapping("/users")
public ApiResponse<List<User>> getUsers() {
    return ApiResponse.success(userService.findAll());
}
// 요청/응답이 자동으로 로깅됩니다
```

## Pointcut 표현식

- `execution(* com.example.controller..*(..))` - Controller 모든 메서드
- `execution(* com.example.service..*(..))` - Service 모든 메서드
- `@annotation(CheckPermission)` - 특정 어노테이션이 붙은 메서드
