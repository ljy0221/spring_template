# JWT + Spring Security

JWT(JSON Web Token) 기반 인증/인가를 구현한 Spring Security 설정입니다.

## 📁 파일 구조

```
jwt/
├── JwtTokenProvider.java          # JWT 토큰 생성/검증
├── JwtAuthenticationFilter.java   # JWT 인증 필터
├── SecurityConfig.java             # Spring Security 설정
├── AuthController.java             # 인증 API 컨트롤러
├── application.yml                 # JWT 설정
└── README.md
```

## 🎯 주요 기능

- ✅ JWT Access Token / Refresh Token 생성
- ✅ 토큰 기반 인증/인가
- ✅ Stateless 세션 관리
- ✅ 권한별 접근 제어
- ✅ 비밀번호 암호화 (BCrypt)

## 📦 필요한 의존성

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-security'
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-validation'

    // JWT
    implementation 'io.jsonwebtoken:jjwt-api:0.12.3'
    runtimeOnly 'io.jsonwebtoken:jjwt-impl:0.12.3'
    runtimeOnly 'io.jsonwebtoken:jjwt-jackson:0.12.3'

    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
}
```

## 🚀 사용 방법

### 1. 파일 복사 및 설정

```bash
src/main/java/com/yourproject/security/jwt/JwtTokenProvider.java
src/main/java/com/yourproject/security/jwt/JwtAuthenticationFilter.java
src/main/java/com/yourproject/security/config/SecurityConfig.java
src/main/java/com/yourproject/controller/AuthController.java
```

### 2. application.yml 설정

```yaml
jwt:
  secret: your-256-bit-secret-key-must-be-at-least-32-characters-long
  access-token-validity-in-seconds: 3600      # 1시간
  refresh-token-validity-in-seconds: 604800   # 7일
```

### 3. API 사용 예제

#### 로그인
```bash
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}

# 응답
{
  "code": "200",
  "message": "성공",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

#### 인증이 필요한 API 호출
```bash
GET /api/users/me
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

#### Access Token 재발급
```bash
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

### 4. 권한 체크

```java
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    // 방법 1: SecurityConfig에서 설정
    @GetMapping("/users")
    public ApiResponse<List<User>> getUsers() {
        // /api/admin/** 는 ADMIN 권한 필요
        return ApiResponse.success(userService.findAll());
    }

    // 방법 2: @PreAuthorize 사용
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ApiResponse.success();
    }

    // 방법 3: 메서드 내에서 직접 체크
    @GetMapping("/stats")
    public ApiResponse<Stats> getStats() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (!auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
            throw new AccessDeniedException("관리자 권한이 필요합니다");
        }
        return ApiResponse.success(statsService.getStats());
    }
}
```

## 🔧 커스터마이징

### 1. UserDetailsService 구현

```java
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다: " + email));

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                        .toList())
                .build();
    }
}
```

### 2. Refresh Token Redis 저장

```java
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RedisTemplate<String, String> redisTemplate;

    private static final String REFRESH_TOKEN_PREFIX = "refresh_token:";
    private static final long REFRESH_TOKEN_EXPIRE_TIME = 7 * 24 * 60 * 60; // 7일

    public void save(String username, String refreshToken) {
        redisTemplate.opsForValue().set(
                REFRESH_TOKEN_PREFIX + username,
                refreshToken,
                REFRESH_TOKEN_EXPIRE_TIME,
                TimeUnit.SECONDS
        );
    }

    public Optional<String> find(String username) {
        String token = redisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + username);
        return Optional.ofNullable(token);
    }

    public void delete(String username) {
        redisTemplate.delete(REFRESH_TOKEN_PREFIX + username);
    }
}
```

## 💡 보안 권장사항

1. **Secret Key 관리**
   - 256비트(32바이트) 이상 사용
   - 환경 변수로 관리: `${JWT_SECRET}`
   - 운영/개발 환경 분리

2. **Token 만료 시간**
   - Access Token: 15분~1시간
   - Refresh Token: 1주일~1개월

3. **HTTPS 사용**
   - 운영 환경에서는 필수

4. **Refresh Token 저장**
   - Redis나 DB에 저장하여 관리
   - 로그아웃 시 삭제

5. **CORS 설정**
   - 허용할 도메인만 명시

## ⚠️ 주의사항

- JWT는 Stateless이므로 서버에서 강제 로그아웃 불가 (Refresh Token을 DB/Redis에서 삭제하여 간접적으로 처리)
- Access Token은 짧게, Refresh Token은 길게 설정
- 민감한 정보는 JWT Payload에 포함하지 말 것

## 🔗 관련 템플릿

- `02-exception/global-handler` - 인증 예외 처리
- `10-cache/redis` - Refresh Token 저장
- `13-web/cors` - CORS 설정
