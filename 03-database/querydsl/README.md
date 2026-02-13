# QueryDSL 설정

타입 안전한 쿼리 작성을 위한 QueryDSL 설정입니다.

## 파일

- `QueryDslConfig.java` - QueryDSL 설정
- `build.gradle` - Gradle 설정 예제

## 사용 예제

```java
@Repository
@RequiredArgsConstructor
public class UserRepositoryCustomImpl implements UserRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    @Override
    public List<User> search(String keyword, Pageable pageable) {
        return queryFactory
                .selectFrom(user)
                .where(user.name.contains(keyword)
                        .or(user.email.contains(keyword)))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();
    }
}
```

## Q클래스 생성

```bash
./gradlew clean build
# build/generated/querydsl 에 Q클래스 생성됨
```
