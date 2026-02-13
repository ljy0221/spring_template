# JPA Auditing & BaseEntity

엔티티의 생성일시, 수정일시, 생성자, 수정자를 자동으로 관리하는 JPA Auditing 기능입니다.

## 📁 파일 구조

```
jpa-auditing/
├── JpaAuditingConfig.java    # JPA Auditing 설정
├── BaseTimeEntity.java        # 시간 정보만 포함하는 기본 엔티티
├── BaseEntity.java            # 시간 + 사용자 정보 포함 기본 엔티티
├── ExampleEntity.java         # 사용 예제
├── application.yml            # 설정 예시
└── README.md
```

## 🎯 주요 기능

- ✅ 생성일시(`createdAt`) 자동 설정
- ✅ 수정일시(`updatedAt`) 자동 갱신
- ✅ 생성자(`createdBy`) 자동 설정
- ✅ 수정자(`updatedBy`) 자동 갱신
- ✅ Spring Security 연동 지원
- ✅ 중복 코드 제거 및 일관성 유지

## 📦 필요한 의존성

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    implementation 'org.springframework.boot:spring-boot-starter-security'  // 선택사항
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'

    // 데이터베이스 드라이버 (예시: MySQL)
    runtimeOnly 'com.mysql:mysql-connector-j'
}
```

## 🚀 사용 방법

### 1. 파일 복사

```bash
src/main/java/com/yourproject/config/JpaAuditingConfig.java
src/main/java/com/yourproject/common/entity/BaseTimeEntity.java
src/main/java/com/yourproject/common/entity/BaseEntity.java
```

### 2. 엔티티에 적용

#### BaseEntity 사용 (생성/수정 일시 + 사용자)

```java
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    public User(String name, String email) {
        this.name = name;
        this.email = email;
    }

    // createdAt, updatedAt, createdBy, updatedBy는 자동 관리됨
}
```

#### BaseTimeEntity 사용 (생성/수정 일시만)

```java
@Entity
@Table(name = "posts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    public Post(String title) {
        this.title = title;
    }

    // createdAt, updatedAt은 자동 관리됨
}
```

### 3. 사용 예제

```java
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User createUser(CreateUserRequest request) {
        User user = new User(request.getName(), request.getEmail());

        // 저장 시 자동으로 설정됨:
        // - createdAt: 현재 시각
        // - updatedAt: 현재 시각
        // - createdBy: 현재 인증된 사용자 (예: "hong@example.com")
        // - updatedBy: 현재 인증된 사용자
        return userRepository.save(user);
    }

    public User updateUser(Long id, UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("1003", "사용자를 찾을 수 없습니다"));

        user.updateName(request.getName());

        // 저장 시 자동으로 갱신됨:
        // - updatedAt: 현재 시각
        // - updatedBy: 현재 인증된 사용자
        // - createdAt, createdBy는 변경되지 않음
        return userRepository.save(user);
    }
}
```

## 🔧 커스터마이징

### 1. Spring Security 없이 사용

`JpaAuditingConfig.java`를 수정하여 ThreadLocal 등으로 사용자 정보 관리:

```java
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            // ThreadLocal에서 사용자 정보 가져오기
            String currentUser = UserContext.getCurrentUser();
            return Optional.ofNullable(currentUser)
                    .or(() -> Optional.of("system"));
        };
    }
}

// UserContext 예시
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
```

Interceptor에서 사용자 정보 설정:

```java
@Component
public class UserContextInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                            HttpServletResponse response,
                            Object handler) {
        // 헤더나 세션에서 사용자 정보 추출
        String userId = request.getHeader("X-User-Id");
        if (userId != null) {
            UserContext.setCurrentUser(userId);
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                               HttpServletResponse response,
                               Object handler,
                               Exception ex) {
        UserContext.clear();
    }
}
```

### 2. 사용자 ID를 Long 타입으로 변경

```java
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<Long> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.empty();
            }

            // UserDetails에서 ID 추출
            Object principal = authentication.getPrincipal();
            if (principal instanceof CustomUserDetails) {
                return Optional.of(((CustomUserDetails) principal).getId());
            }

            return Optional.empty();
        };
    }
}
```

BaseEntity 수정:

```java
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @CreatedBy
    @Column(name = "created_by", nullable = false, updatable = false)
    private Long createdBy;  // String → Long

    @LastModifiedBy
    @Column(name = "updated_by", nullable = false)
    private Long updatedBy;  // String → Long
}
```

### 3. LocalDateTime 대신 Instant 사용

```java
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
```

### 4. 컬럼명 변경

```java
@CreatedDate
@Column(name = "reg_date", nullable = false, updatable = false)  // 원하는 컬럼명
private LocalDateTime createdAt;
```

### 5. Null 허용 (선택적 필드)

```java
@CreatedBy
@Column(name = "created_by", updatable = false)  // nullable = true (기본값)
private String createdBy;
```

## 💡 활용 팁

### 1. 조회 시 자동으로 DTO 변환

```java
@Getter
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String createdBy;
    private String updatedBy;

    public static UserResponse from(User user) {
        UserResponse response = new UserResponse();
        response.id = user.getId();
        response.name = user.getName();
        response.email = user.getEmail();
        response.createdAt = user.getCreatedAt();
        response.updatedAt = user.getUpdatedAt();
        response.createdBy = user.getCreatedBy();
        response.updatedBy = user.getUpdatedBy();
        return response;
    }
}
```

### 2. 최근 수정된 항목 조회

```java
public interface UserRepository extends JpaRepository<User, Long> {

    // 최근 수정된 순으로 조회
    List<User> findAllByOrderByUpdatedAtDesc();

    // 특정 기간 동안 수정된 항목
    List<User> findByUpdatedAtBetween(LocalDateTime start, LocalDateTime end);

    // 특정 사용자가 생성한 항목
    List<User> findByCreatedBy(String username);
}
```

### 3. Soft Delete와 결합

소프트 삭제 기능은 `03-database/soft-delete` 템플릿 참고

### 4. Auditing 비활성화 (특정 작업)

```java
@Service
public class UserService {

    @Autowired
    private EntityManager entityManager;

    public void updateWithoutAuditing(Long userId, String name) {
        // Auditing을 비활성화하고 직접 업데이트
        Query query = entityManager.createQuery(
            "UPDATE User u SET u.name = :name WHERE u.id = :id"
        );
        query.setParameter("name", name);
        query.setParameter("id", userId);
        query.executeUpdate();
    }
}
```

## ⚠️ 주의사항

1. **@EnableJpaAuditing 위치**
   - `@SpringBootApplication` 클래스에 직접 추가하지 말고 별도의 Config 클래스 사용
   - 테스트 시 문제 방지

2. **Auditing은 JPA를 통한 변경에만 적용**
   - JPQL, QueryDSL의 UPDATE/DELETE 쿼리는 Auditing 미적용
   - 직접 SQL 실행 시에도 적용되지 않음

3. **Bulk 연산 주의**
   ```java
   // ❌ Auditing 적용 안 됨
   @Modifying
   @Query("UPDATE User u SET u.name = :name WHERE u.id = :id")
   void updateName(@Param("id") Long id, @Param("name") String name);

   // ✅ Auditing 적용됨
   User user = userRepository.findById(id).orElseThrow();
   user.updateName(name);
   userRepository.save(user);
   ```

4. **@CreatedDate, @CreatedBy는 최초 저장 시에만**
   - `updatable = false` 속성으로 이후 변경 방지
   - 실수로 변경하려 해도 무시됨

5. **시간대(TimeZone) 고려**
   - LocalDateTime은 서버 시간대 사용
   - 글로벌 서비스라면 Instant 또는 ZonedDateTime 고려

## 🔗 관련 템플릿

- `03-database/soft-delete` - 소프트 삭제 기능
- `04-security/jwt` - Spring Security 연동
- `03-database/querydsl` - QueryDSL과 함께 사용
