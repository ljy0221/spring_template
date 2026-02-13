# 상세 에러 응답 (ErrorResponse)

예외 발생 시 클라이언트에게 상세한 에러 정보를 제공하기 위한 에러 응답 구조입니다.
Global Exception Handler와 함께 사용됩니다.

## 📁 파일 구조

```
error-response/
├── ErrorResponse.java    # 에러 응답 클래스
└── README.md
```

## 🎯 주요 기능

- ✅ 상세 에러 정보 제공 (코드, 메시지, 상태, 경로 등)
- ✅ Validation 에러 필드별 상세 정보
- ✅ 추가 에러 정보 Map 지원
- ✅ 타임스탬프 자동 추가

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

### Global Exception Handler에서 사용

`ErrorResponse`는 주로 `@RestControllerAdvice`에서 사용됩니다:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. 기본 예외 처리
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(
            IllegalArgumentException ex,
            HttpServletRequest request
    ) {
        ErrorResponse errorResponse = ErrorResponse.of(
                "400",
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                request.getRequestURI()
        );
        return ResponseEntity.badRequest().body(errorResponse);
    }

    // 2. Validation 예외 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        ErrorResponse errorResponse = ErrorResponse.of(
                "422",
                "입력값 검증에 실패했습니다",
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                request.getRequestURI(),
                ex.getBindingResult().getFieldErrors()
        );
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(errorResponse);
    }

    // 3. 추가 정보를 포함한 예외 처리
    @ExceptionHandler(CustomBusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            CustomBusinessException ex,
            HttpServletRequest request
    ) {
        Map<String, Object> details = Map.of(
                "errorType", ex.getErrorType(),
                "userId", ex.getUserId(),
                "transactionId", ex.getTransactionId()
        );

        ErrorResponse errorResponse = ErrorResponse.of(
                ex.getErrorCode(),
                ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                request.getRequestURI(),
                details
        );
        return ResponseEntity.badRequest().body(errorResponse);
    }
}
```

## 📤 응답 형식

### 1. 기본 에러 응답

```json
{
  "code": "404",
  "message": "사용자를 찾을 수 없습니다",
  "status": 404,
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/users/999"
}
```

### 2. Validation 에러 응답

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
    },
    {
      "field": "password",
      "rejectedValue": "123",
      "message": "비밀번호는 8자 이상이어야 합니다"
    }
  ]
}
```

### 3. 추가 정보를 포함한 에러 응답

```json
{
  "code": "1007",
  "message": "잔액이 부족합니다",
  "status": 400,
  "timestamp": "2024-01-15T10:30:00",
  "path": "/api/payments",
  "details": {
    "errorType": "INSUFFICIENT_BALANCE",
    "userId": 123,
    "transactionId": "TXN-20240115-001",
    "currentBalance": 10000,
    "requiredAmount": 50000
  }
}
```

## 🔧 커스터마이징

### 1. 거부된 값 제외 (보안)

민감한 정보(비밀번호 등)는 응답에서 제외:

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ErrorResponse> handleValidationException(
        MethodArgumentNotValidException ex,
        HttpServletRequest request
) {
    List<ErrorResponse.FieldErrorDetail> fieldErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(error -> {
                // 비밀번호 필드는 값 제외
                if (error.getField().contains("password")) {
                    return ErrorResponse.FieldErrorDetail.ofWithoutValue(error);
                }
                return ErrorResponse.FieldErrorDetail.of(error);
            })
            .collect(Collectors.toList());

    // ...
}
```

### 2. 에러 필드 추가

```java
public class ErrorResponse {
    private String code;
    private String message;
    private int status;
    private LocalDateTime timestamp;
    private String path;
    private List<FieldErrorDetail> fieldErrors;
    private Map<String, Object> details;

    // 추가 필드
    private String traceId;        // 추적 ID
    private String errorId;        // 고유 에러 ID
    private String suggestion;     // 해결 방법 제안
    private String documentUrl;    // 관련 문서 URL

    // ...
}
```

### 3. 에러 로깅과 함께 사용

```java
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(
            Exception ex,
            HttpServletRequest request
    ) {
        String errorId = UUID.randomUUID().toString();

        // 에러 로깅
        log.error("Error ID: {} | Path: {} | Message: {}",
                errorId, request.getRequestURI(), ex.getMessage(), ex);

        ErrorResponse errorResponse = ErrorResponse.of(
                "500",
                "서버 내부 오류가 발생했습니다. 에러 ID: " + errorId,
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request.getRequestURI()
        );

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(errorResponse);
    }
}
```

## 💡 활용 팁

### 1. 커스텀 예외 클래스 정의

```java
@Getter
public class BusinessException extends RuntimeException {
    private final String errorCode;
    private final Map<String, Object> details;

    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.details = new HashMap<>();
    }

    public BusinessException(String errorCode, String message, Map<String, Object> details) {
        super(message);
        this.errorCode = errorCode;
        this.details = details;
    }
}
```

### 2. 환경별 에러 정보 제어

개발 환경에서는 상세 정보, 운영 환경에서는 간략한 정보:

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
        String message = "prod".equals(activeProfile)
                ? "서버 내부 오류가 발생했습니다"  // 운영: 간략한 메시지
                : ex.getMessage();                  // 개발: 상세 메시지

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

        ErrorResponse errorResponse = ErrorResponse.of(
                ex.getErrorCode(),
                message,
                HttpStatus.BAD_REQUEST.value(),
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }
}
```

## ⚠️ 주의사항

1. **민감한 정보 노출 주의**
   - 비밀번호, 토큰 등은 `rejectedValue`에서 제외
   - 스택 트레이스는 운영 환경에서 노출 금지

2. **에러 메시지 일관성**
   - 모든 에러는 `ErrorResponse` 형식으로 통일
   - 클라이언트가 파싱하기 쉽도록 구조 유지

3. **에러 로깅**
   - 모든 에러는 로그로 남기기
   - 추적 가능한 ID 부여

4. **HTTP 상태 코드와 내부 에러 코드 분리**
   - HTTP 상태 코드: 표준 프로토콜
   - 내부 에러 코드: 비즈니스 로직 구분

## 🔗 관련 템플릿

- `02-exception/global-handler` - Global Exception Handler (필수)
- `01-api-response/common-response` - 성공 응답
- `05-validation/custom-validators` - Validation과 함께 사용
