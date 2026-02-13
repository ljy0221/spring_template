# Global Exception Handler

Spring Boot 애플리케이션에서 발생하는 모든 예외를 일관되게 처리하는 글로벌 예외 핸들러입니다.

## 📁 파일 구조

```
global-handler/
├── GlobalExceptionHandler.java           # 글로벌 예외 처리기
├── BusinessException.java                # 커스텀 비즈니스 예외
├── ExceptionExampleController.java       # 사용 예제
└── README.md
```

## 🎯 주요 기능

- ✅ 모든 예외를 일관된 형식(`ErrorResponse`)으로 응답
- ✅ Validation 에러 상세 정보 제공
- ✅ HTTP 표준 에러 처리
- ✅ 커스텀 비즈니스 예외 처리
- ✅ 에러 로깅 및 추적 ID 생성

## 📦 필요한 의존성

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-validation'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
}
```

## 🚀 사용 방법

### 1. 파일 복사

```bash
# 패키지 경로에 맞게 복사
src/main/java/com/yourproject/common/exception/GlobalExceptionHandler.java
src/main/java/com/yourproject/common/exception/BusinessException.java
```

### 2. application.yml 설정

404 에러를 처리하려면 다음 설정 추가:

```yaml
spring:
  mvc:
    throw-exception-if-no-handler-found: true
  web:
    resources:
      add-mappings: false
```

### 3. 처리되는 예외 목록

| 예외 타입 | HTTP 상태 | 설명 |
|----------|----------|------|
| `MethodArgumentNotValidException` | 422 | @Valid 검증 실패 |
| `BindException` | 422 | @ModelAttribute 바인딩 실패 |
| `MissingServletRequestParameterException` | 400 | 필수 파라미터 누락 |
| `MethodArgumentTypeMismatchException` | 400 | 타입 불일치 |
| `HttpMessageNotReadableException` | 400 | JSON 파싱 실패 |
| `HttpRequestMethodNotSupportedException` | 405 | 지원하지 않는 HTTP 메서드 |
| `HttpMediaTypeNotSupportedException` | 415 | 지원하지 않는 미디어 타입 |
| `NoHandlerFoundException` | 404 | 핸들러를 찾을 수 없음 |
| `AccessDeniedException` | 403 | 권한 없음 |
| `IllegalArgumentException` | 400 | 잘못된 인자 |
| `IllegalStateException` | 400 | 잘못된 상태 |
| `BusinessException` | 400 | 비즈니스 로직 예외 |
| `Exception` | 500 | 기타 모든 예외 |

## 💡 사용 예제

### 1. Validation 예외

```java
@PostMapping("/users")
public ApiResponse<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
    // Validation 실패 시 자동으로 MethodArgumentNotValidException 발생
    // GlobalExceptionHandler에서 처리
    return ApiResponse.success(userService.create(request));
}

@Getter
@Setter
class CreateUserRequest {
    @NotBlank(message = "이름은 필수입니다")
    @Size(min = 2, max = 50, message = "이름은 2자 이상 50자 이하여야 합니다")
    private String name;

    @Email(message = "올바른 이메일 형식이 아닙니다")
    private String email;
}
```

**응답:**
```json
{
  "code": "422",
  "message": "입력값 검증에 실패했습니다",
  "status": 422,
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/users",
  "fieldErrors": [
    {
      "field": "email",
      "rejectedValue": "invalid-email",
      "message": "올바른 이메일 형식이 아닙니다"
    }
  ]
}
```

### 2. BusinessException - 기본 사용

```java
@PostMapping("/login")
public ApiResponse<LoginResponse> login(@RequestBody LoginRequest request) {
    User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new BusinessException("1003", "사용자를 찾을 수 없습니다"));

    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
        throw new BusinessException("1004", "비밀번호가 일치하지 않습니다");
    }

    return ApiResponse.success(loginService.login(user));
}
```

**응답:**
```json
{
  "code": "1004",
  "message": "비밀번호가 일치하지 않습니다",
  "status": 400,
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/login"
}
```

### 3. BusinessException - 상세 정보 포함

```java
@PostMapping("/payments")
public ApiResponse<PaymentResponse> processPayment(@RequestBody PaymentRequest request) {
    Account account = accountService.findById(request.getAccountId());

    if (account.getBalance() < request.getAmount()) {
        throw new BusinessException(
                "1007",
                "잔액이 부족합니다",
                Map.of(
                        "currentBalance", account.getBalance(),
                        "requiredAmount", request.getAmount(),
                        "shortage", request.getAmount() - account.getBalance()
                )
        );
    }

    return ApiResponse.success(paymentService.process(request));
}
```

**응답:**
```json
{
  "code": "1007",
  "message": "잔액이 부족합니다",
  "status": 400,
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/payments",
  "details": {
    "currentBalance": 10000,
    "requiredAmount": 50000,
    "shortage": 40000
  }
}
```

### 4. BusinessException - Builder 패턴

```java
@PostMapping("/orders")
public ApiResponse<OrderResponse> createOrder(@RequestBody OrderRequest request) {
    Product product = productService.findById(request.getProductId());

    if (product.getStock() < request.getQuantity()) {
        throw new BusinessException("1008", "재고가 부족합니다")
                .addDetail("productId", product.getId())
                .addDetail("productName", product.getName())
                .addDetail("requestedQuantity", request.getQuantity())
                .addDetail("availableStock", product.getStock());
    }

    return ApiResponse.success(orderService.create(request));
}
```

### 5. IllegalArgumentException

```java
@GetMapping("/users/{id}")
public ApiResponse<UserResponse> getUser(@PathVariable Long id) {
    if (id <= 0) {
        throw new IllegalArgumentException("ID는 양수여야 합니다");
    }

    User user = userService.findById(id);
    return ApiResponse.success(UserResponse.from(user));
}
```

## 🔧 커스터마이징

### 1. BusinessException에 Handler 추가

`GlobalExceptionHandler.java`에서 주석을 해제하고 사용:

```java
@ExceptionHandler(BusinessException.class)
public ResponseEntity<ErrorResponse> handleBusinessException(
        BusinessException ex,
        HttpServletRequest request
) {
    log.warn("Business exception [{}]: {}", ex.getErrorCode(), ex.getMessage());

    ErrorResponse errorResponse = ErrorResponse.of(
            ex.getErrorCode(),
            ex.getMessage(),
            HttpStatus.BAD_REQUEST.value(),
            request.getRequestURI(),
            ex.getDetails()
    );

    return ResponseEntity.badRequest().body(errorResponse);
}
```

### 2. 커스텀 예외 추가

프로젝트별 예외 클래스 생성:

```java
@Getter
public class UserNotFoundException extends BusinessException {
    public UserNotFoundException(Long userId) {
        super("1003", "사용자를 찾을 수 없습니다");
        addDetail("userId", userId);
    }
}

@Getter
public class DuplicateEmailException extends BusinessException {
    public DuplicateEmailException(String email) {
        super("1001", "이미 사용 중인 이메일입니다");
        addDetail("email", email);
    }
}
```

Handler 추가:

```java
@ExceptionHandler(UserNotFoundException.class)
public ResponseEntity<ErrorResponse> handleUserNotFound(
        UserNotFoundException ex,
        HttpServletRequest request
) {
    ErrorResponse errorResponse = ErrorResponse.of(
            ex.getErrorCode(),
            ex.getMessage(),
            HttpStatus.NOT_FOUND.value(),
            request.getRequestURI(),
            ex.getDetails()
    );

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
}
```

### 3. 환경별 에러 메시지 제어

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception ex,
            HttpServletRequest request
    ) {
        String errorId = UUID.randomUUID().toString();
        log.error("Error [{}]: {}", errorId, ex.getMessage(), ex);

        // 운영 환경에서는 상세 에러 메시지 숨김
        String message = "prod".equals(activeProfile)
                ? "서버 내부 오류가 발생했습니다. 오류 ID: " + errorId
                : ex.getMessage();

        ErrorResponse errorResponse = ErrorResponse.of(
                "500",
                message,
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }
}
```

### 4. Slack 알림 연동

```java
@ExceptionHandler(Exception.class)
public ResponseEntity<ErrorResponse> handleException(
        Exception ex,
        HttpServletRequest request
) {
    String errorId = UUID.randomUUID().toString();
    log.error("Error [{}]: {}", errorId, ex.getMessage(), ex);

    // Slack 알림 전송 (운영 환경에만)
    if ("prod".equals(activeProfile)) {
        slackService.sendErrorNotification(errorId, ex, request);
    }

    // ... 응답 생성
}
```

## 💡 활용 팁

### 1. 에러 코드 체계 정리

```
1xxx: 사용자 관련 에러
  1001: 중복된 이메일
  1002: 중복된 사용자명
  1003: 사용자를 찾을 수 없음
  1004: 잘못된 비밀번호

2xxx: 주문 관련 에러
  2001: 주문을 찾을 수 없음
  2002: 결제 실패
  2003: 배송 지연

3xxx: 상품 관련 에러
  3001: 상품을 찾을 수 없음
  3002: 재고 부족
```

### 2. 공통 예외 처리 메서드

```java
private ResponseEntity<ErrorResponse> createErrorResponse(
        String code,
        String message,
        HttpStatus status,
        HttpServletRequest request
) {
    ErrorResponse errorResponse = ErrorResponse.of(
            code,
            message,
            status.value(),
            request.getRequestURI()
    );

    return ResponseEntity.status(status).body(errorResponse);
}
```

### 3. 다국어 지원

```java
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messageSource;

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex,
            HttpServletRequest request,
            Locale locale
    ) {
        String message = messageSource.getMessage(
                ex.getErrorCode(),
                null,
                ex.getMessage(),
                locale
        );

        // ...
    }
}
```

## ⚠️ 주의사항

1. **민감한 정보 노출 주의**
   - 운영 환경에서는 스택 트레이스, 내부 에러 메시지 노출 금지
   - 에러 ID만 사용자에게 전달하고, 상세 내용은 로그로 기록

2. **에러 로깅**
   - 모든 예외는 로그로 남기기
   - 운영 환경에서는 ERROR 레벨로, 개발 환경에서는 WARN 레벨 사용

3. **HTTP 상태 코드**
   - 적절한 HTTP 상태 코드 사용
   - 비즈니스 에러도 상황에 맞는 상태 코드 선택

4. **성능**
   - 예외는 비용이 높으므로 정상 흐름 제어에 사용하지 말 것
   - 예외는 실제 예외 상황에만 사용

## 🔗 관련 템플릿

- `01-api-response/error-response` - ErrorResponse 클래스 (필수)
- `01-api-response/common-response` - 성공 응답
- `05-validation/custom-validators` - Validation
- `04-security/jwt` - 인증 예외 처리
