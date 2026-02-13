package com.example.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 사용자 이벤트
 */
@Getter
@RequiredArgsConstructor
public class UserEvent {
    private final Long userId;
    private final String eventType; // "CREATED", "UPDATED", "DELETED"
}

/* 이벤트 발행
@Service
@RequiredArgsConstructor
public class UserService {

    private final ApplicationEventPublisher eventPublisher;

    public User create(CreateUserRequest request) {
        User user = // ... 사용자 생성
        eventPublisher.publishEvent(new UserEvent(user.getId(), "CREATED"));
        return user;
    }
}

// 이벤트 리스너
@Component
@Slf4j
public class UserEventListener {

    @EventListener
    public void handleUserEvent(UserEvent event) {
        log.info("User event: {} - {}", event.getEventType(), event.getUserId());
        // 이메일 발송, 알림 전송 등
    }

    @Async
    @EventListener
    public void handleUserEventAsync(UserEvent event) {
        // 비동기로 처리
    }
}
*/
