# API 공통 응답 포맷 (ApiResponse)

모든 API 응답을 일관된 형식으로 관리하기 위한 공통 응답 구조입니다.

## 📁 파일 구조

```
common-response/
├── ApiResponse.java          # 공통 응답 클래스
├── ResultCode.java           # 응답 코드 정의
├── ExampleController.java    # 사용 예제
└── README.md
```

## 🎯 주요 기능

- ✅ 일관된 API 응답 포맷
- ✅ 성공/실패 응답 구분
- ✅ 응답 코드 및 메시지 표준화
- ✅ 타임스탬프 자동 추가
- ✅ Null 필드 자동 제외 (JsonInclude)

## 📦 필요한 의존성

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    implementation 'com.fasterxml.jackson.core:jackson-databind'
}
```

## 🚀 사용 방법

### 1. 파일 복사

```bash
# 패키지 경로에 맞게 복사
src/main/java/com/yourproject/common/response/ApiResponse.java
src/main/java/com/yourproject/common/response/ResultCode.java
```

### 2. Controller에서 사용

#### 성공 응답 - 데이터 포함
```java
@GetMapping("/users/{id}")
public ApiResponse<UserResponse> getUser(@PathVariable Long id) {
    UserResponse user = userService.findById(id);
    return ApiResponse.success(user);
}
```

#### 성공 응답 - 데이터 없음
```java
@DeleteMapping("/users/{id}")
public ApiResponse<Void> deleteUser(@PathVariable Long id) {
    userService.delete(id);
    return ApiResponse.success();
}
```

#### 성공 응답 - 커스텀 메시지
```java
@PostMapping("/users")
public ApiResponse<UserResponse> createUser(@RequestBody CreateUserRequest request) {
    UserResponse user = userService.create(request);
    return ApiResponse.success("사용자가 생성되었습니다", user);
}
```

#### 실패 응답
```java
@PostMapping("/login")
public ApiResponse<Void> login(@RequestBody LoginRequest request) {
    if (!authService.validate(request)) {
        return ApiResponse.fail(ResultCode.INVALID_PASSWORD);
    }
    return ApiResponse.success();
}
```

## 📤 응답 형식

### 성공 응답
```json
{
  "code": "200",
  "message": "성공",
  "data": {
    "id": 1,
    "name": "홍길동",
    "email": "hong@example.com"
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

### 실패 응답
```json
{
  "code": "1004",
  "message": "비밀번호가 일치하지 않습니다",
  "timestamp": "2024-01-15T10:30:00"
}
```

### 데이터가 없는 성공 응답
```json
{
  "code": "200",
  "message": "성공",
  "timestamp": "2024-01-15T10:30:00"
}
```

## 🔧 커스터마이징

### ResultCode 추가

프로젝트에 필요한 응답 코드를 `ResultCode.java`에 추가하세요:

```java
public enum ResultCode {
    // 기존 코드...

    // 프로젝트별 커스텀 코드 추가
    ORDER_NOT_FOUND("2001", "주문을 찾을 수 없습니다"),
    PAYMENT_FAILED("2002", "결제에 실패했습니다"),
    SHIPPING_DELAYED("2003", "배송이 지연되고 있습니다");

    // ...
}
```

### 응답 필드 추가

필요시 `ApiResponse.java`에 필드를 추가할 수 있습니다:

```java
public class ApiResponse<T> {
    private String code;
    private String message;
    private T data;
    private LocalDateTime timestamp;
    private String requestId;  // 요청 추적용 ID 추가
    private Map<String, Object> metadata;  // 메타데이터 추가

    // ...
}
```

## 💡 활용 팁

1. **Global Exception Handler와 함께 사용**
   - `@RestControllerAdvice`에서 예외를 catch하여 `ApiResponse.fail()`로 응답

2. **ResponseEntity와 함께 사용**
   ```java
   @PostMapping("/users")
   public ResponseEntity<ApiResponse<UserResponse>> createUser(@RequestBody CreateUserRequest request) {
       UserResponse user = userService.create(request);
       return ResponseEntity
           .status(HttpStatus.CREATED)
           .body(ApiResponse.success(user));
   }
   ```

3. **페이징 응답과 결합**
   - `ApiResponse<Page<T>>` 형태로 사용
   - 또는 별도의 `PageResponse` 클래스 생성

## ⚠️ 주의사항

- `ResultCode`는 비즈니스 도메인에 맞게 수정하여 사용하세요
- HTTP 상태 코드와 별개로 내부 응답 코드를 관리합니다
- `@JsonInclude(JsonInclude.Include.NON_NULL)`로 null 필드는 응답에서 제외됩니다

## 🔗 관련 템플릿

- `02-exception/global-handler` - 예외 처리와 함께 사용
- `01-api-response/pagination` - 페이징 응답
- `01-api-response/error-response` - 상세 에러 응답
