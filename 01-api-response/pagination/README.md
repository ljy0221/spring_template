# 페이징 응답 (PageResponse)

Spring Data JPA의 `Page` 객체를 클라이언트 친화적인 형식으로 변환하는 페이징 응답 구조입니다.

## 📁 파일 구조

```
pagination/
├── PageResponse.java                    # 페이징 응답 클래스
├── PaginationExampleController.java     # 사용 예제
└── README.md
```

## 🎯 주요 기능

- ✅ Spring Data JPA `Page` → 클라이언트 친화적 형식 변환
- ✅ 페이징 메타정보 자동 포함 (총 개수, 페이지 수 등)
- ✅ DTO 변환 지원
- ✅ ApiResponse와 결합 가능

## 📦 필요한 의존성

```gradle
dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
}
```

## 🚀 사용 방법

### 1. Controller에서 사용

#### 기본 페이징
```java
@GetMapping("/users")
public ApiResponse<PageResponse<User>> getUsers(Pageable pageable) {
    Page<User> page = userService.findAll(pageable);
    return ApiResponse.success(PageResponse.of(page));
}
```

#### DTO 변환과 함께 페이징
```java
@GetMapping("/users")
public ApiResponse<PageResponse<UserResponse>> getUsers(Pageable pageable) {
    Page<User> page = userService.findAll(pageable);
    List<UserResponse> content = page.getContent().stream()
        .map(UserResponse::from)
        .toList();
    return ApiResponse.success(PageResponse.of(page, content));
}
```

#### 검색 + 페이징
```java
@GetMapping("/users/search")
public ApiResponse<PageResponse<UserResponse>> searchUsers(
        String keyword,
        Pageable pageable
) {
    Page<User> page = userService.search(keyword, pageable);
    List<UserResponse> content = page.map(UserResponse::from).getContent();
    return ApiResponse.success(PageResponse.of(page, content));
}
```

### 2. 페이징 파라미터 설정

#### @PageableDefault 사용
```java
@GetMapping("/users")
public ApiResponse<PageResponse<UserResponse>> getUsers(
        @PageableDefault(
            size = 10,                              // 기본 페이지 크기
            sort = "createdAt",                     // 기본 정렬 필드
            direction = Sort.Direction.DESC         // 기본 정렬 방향
        ) Pageable pageable
) {
    // ...
}
```

#### 다중 정렬
```java
@PageableDefault(
    size = 20,
    sort = {"createdAt", "id"},  // 여러 필드로 정렬
    direction = Sort.Direction.DESC
)
```

### 3. 클라이언트 요청 예시

#### 기본 요청
```
GET /api/users?page=0&size=10
```

#### 정렬 포함
```
GET /api/users?page=0&size=10&sort=name,asc
```

#### 다중 정렬
```
GET /api/users?page=0&size=10&sort=createdAt,desc&sort=id,asc
```

#### 검색 + 페이징
```
GET /api/users/search?keyword=홍길동&page=0&size=20&sort=name,asc
```

## 📤 응답 형식

```json
{
  "code": "200",
  "message": "성공",
  "data": {
    "content": [
      {
        "id": 1,
        "name": "홍길동",
        "email": "hong@example.com"
      },
      {
        "id": 2,
        "name": "김철수",
        "email": "kim@example.com"
      }
    ],
    "pageInfo": {
      "page": 0,
      "size": 10,
      "totalElements": 100,
      "totalPages": 10,
      "first": true,
      "last": false,
      "empty": false
    }
  },
  "timestamp": "2024-01-15T10:30:00"
}
```

## 🔧 커스터마이징

### 1. 페이지 번호를 1부터 시작하도록 변경

`application.yml`:
```yaml
spring:
  data:
    web:
      pageable:
        one-indexed-parameters: true  # 페이지 번호를 1부터 시작
```

### 2. 기본 페이지 크기 설정

`application.yml`:
```yaml
spring:
  data:
    web:
      pageable:
        default-page-size: 20
        max-page-size: 100
```

### 3. 정렬 파라미터 이름 변경

```java
@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        SortHandlerMethodArgumentResolver sortResolver = new SortHandlerMethodArgumentResolver();
        sortResolver.setSortParameter("orderBy");  // sort → orderBy

        PageableHandlerMethodArgumentResolver pageableResolver =
            new PageableHandlerMethodArgumentResolver(sortResolver);
        pageableResolver.setPageParameterName("pageNum");  // page → pageNum
        pageableResolver.setSizeParameterName("pageSize"); // size → pageSize

        resolvers.add(pageableResolver);
    }
}
```

### 4. PageInfo에 필드 추가

```java
public static class PageInfo {
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
    private boolean first;
    private boolean last;
    private boolean empty;

    // 추가 필드
    private int numberOfElements;  // 현재 페이지의 실제 항목 수
    private boolean hasNext;       // 다음 페이지 존재 여부
    private boolean hasPrevious;   // 이전 페이지 존재 여부
}
```

## 💡 활용 팁

### 1. QueryDSL과 함께 사용

```java
@Repository
public class UserRepositoryCustomImpl implements UserRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<User> searchUsers(String keyword, Pageable pageable) {
        List<User> content = queryFactory
            .selectFrom(user)
            .where(user.name.contains(keyword))
            .offset(pageable.getOffset())
            .limit(pageable.getPageSize())
            .fetch();

        long total = queryFactory
            .selectFrom(user)
            .where(user.name.contains(keyword))
            .fetchCount();

        return new PageImpl<>(content, pageable, total);
    }
}
```

### 2. No Offset 페이징 (성능 최적화)

대용량 데이터에서는 offset 대신 커서 기반 페이징 사용:

```java
@GetMapping("/users/cursor")
public ApiResponse<List<UserResponse>> getUsersCursor(
        @RequestParam(required = false) Long lastId,
        @RequestParam(defaultValue = "20") int size
) {
    List<User> users = userService.findByIdGreaterThan(lastId, size);
    List<UserResponse> content = users.stream()
        .map(UserResponse::from)
        .toList();
    return ApiResponse.success(content);
}
```

### 3. 동적 정렬 처리

```java
public Page<User> findUsers(Pageable pageable) {
    // 정렬 필드 검증
    Sort validatedSort = validateSort(pageable.getSort());
    Pageable validatedPageable = PageRequest.of(
        pageable.getPageNumber(),
        pageable.getPageSize(),
        validatedSort
    );

    return userRepository.findAll(validatedPageable);
}

private Sort validateSort(Sort sort) {
    List<String> allowedProperties = List.of("id", "name", "createdAt");
    // 허용된 필드만 정렬
    // ...
}
```

## ⚠️ 주의사항

1. **N+1 문제 주의**
   - 연관 엔티티가 있는 경우 `@EntityGraph` 또는 `fetch join` 사용

2. **대용량 데이터**
   - 페이지 번호가 큰 경우 성능 저하 (offset 문제)
   - 커서 기반 페이징 고려

3. **정렬 필드 검증**
   - 클라이언트에서 전달된 정렬 필드를 검증하지 않으면 보안 문제 발생 가능

4. **페이지 크기 제한**
   - `max-page-size` 설정으로 과도한 데이터 요청 방지

## 🔗 관련 템플릿

- `01-api-response/common-response` - ApiResponse와 함께 사용
- `03-database/querydsl` - QueryDSL 페이징
- `02-exception/global-handler` - 페이징 에러 처리
