# Custom Validators

Spring Validation의 커스텀 Validator들입니다.

## 파일

- `ValidEmail.java` + `EmailValidator.java` - 이메일 검증
- `ValidPhone.java` - 전화번호 검증

## 사용 예제

```java
public class SignupRequest {
    @ValidEmail
    @NotBlank
    private String email;

    @ValidPhone
    private String phone;
}
```

## 의존성

```gradle
implementation 'org.springframework.boot:spring-boot-starter-validation'
```
