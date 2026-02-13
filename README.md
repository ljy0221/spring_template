# 🍃 Spring Framework Code Templates

Spring Boot 프로젝트 개발 시 자주 사용되는 코드 패턴과 설정을 재사용 가능한 템플릿으로 정리한 레포지토리입니다.

## 📚 템플릿 목록

### 1️⃣ API Response (01-api-response/)
- **common-response** - 공통 API 응답 포맷 (Result<T>, ApiResponse<T>)
- **pagination** - 페이징 응답 처리
- **error-response** - 에러 응답 표준화

### 2️⃣ Exception Handling (02-exception/)
- **global-handler** - @RestControllerAdvice 글로벌 예외 처리

### 3️⃣ Database & Persistence (03-database/)
- **jpa-auditing** - 생성일시/수정일시 자동 관리
- **querydsl** - QueryDSL 설정 및 사용 예제
- **multi-datasource** - 다중 데이터소스 설정
- **soft-delete** - 소프트 삭제 구현

### 4️⃣ Security & Authentication (04-security/)
- **jwt** - JWT 토큰 기반 인증
- **oauth2** - OAuth2 소셜 로그인 (Google, Kakao, Naver)
- **refresh-token** - Refresh Token 관리

### 5️⃣ Validation & Conversion (05-validation/)
- **custom-validators** - 커스텀 밸리데이터 (@ValidEmail, @ValidPhone 등)
- **mapstruct** - DTO ↔ Entity 자동 매핑

### 6️⃣ AOP (06-aop/)
- **logging** - 요청/응답 로깅
- **performance** - 성능 측정
- **custom-annotations** - 커스텀 어노테이션 (@LoginUser, @CheckPermission 등)
- **transaction** - 트랜잭션 관리 패턴

### 7️⃣ Documentation & Monitoring (07-documentation/)
- **swagger** - Swagger/SpringDoc API 문서화
- **actuator** - Health Check 및 모니터링

### 8️⃣ File Handling (08-file/)
- **upload** - 파일 업로드 처리
- **download** - 파일 다운로드 처리
- **excel** - Excel 파일 생성/읽기 (Apache POI)

### 9️⃣ Email (09-email/)
- **smtp** - 이메일 발송 서비스

### 🔟 Caching (10-cache/)
- **redis** - Redis 캐시 설정 및 사용

### 1️⃣1️⃣ Async Processing (11-async/)
- **async-config** - 비동기 처리 설정

### 1️⃣2️⃣ Scheduler (12-scheduler/)
- **scheduled-tasks** - 스케줄 작업 (@Scheduled, Cron)

### 1️⃣3️⃣ Web Configuration (13-web/)
- **cors** - CORS 설정
- **interceptor** - HTTP 인터셉터
- **filter** - 서블릿 필터

### 1️⃣4️⃣ Event (14-event/)
- **spring-events** - 스프링 이벤트 발행/구독

### 1️⃣5️⃣ Messaging (15-messaging/)
- **kafka** - Kafka 메시지 처리
- **rabbitmq** - RabbitMQ 메시지 처리

### 1️⃣6️⃣ Logging (16-logging/)
- **logback** - Logback 로깅 설정

### 1️⃣7️⃣ Testing (17-test/)
- **base-test** - 테스트 기본 설정 클래스

---

## 🚀 사용 방법

1. 필요한 템플릿 디렉토리로 이동
2. README.md에서 사용법 확인
3. 코드 복사 후 프로젝트에 붙여넣기
4. 의존성 추가 (build.gradle 또는 pom.xml)
5. 설정 파일 수정 (application.yml)

## 📦 공통 의존성

대부분의 템플릿은 다음 기본 의존성을 사용합니다:

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
}
```

## 💡 권장 사용 순서

처음 프로젝트를 시작한다면 다음 순서로 적용하는 것을 권장합니다:

1. **API Response** - 공통 응답 구조
2. **Exception Handler** - 예외 처리
3. **JPA Auditing** - 엔티티 기본 필드
4. **Security (JWT)** - 인증/인가
5. **Validation** - 입력 검증
6. **AOP** - 로깅, 성능 측정
7. 그 외 필요한 기능들

## 📝 라이선스

MIT License

## 🤝 기여

이슈 및 PR은 언제나 환영합니다!
