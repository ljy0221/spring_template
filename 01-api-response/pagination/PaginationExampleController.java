package com.example.controller;

import com.example.common.response.ApiResponse;
import com.example.common.response.PageResponse;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * PageResponse 사용 예제
 */
@RestController
@RequestMapping("/api/pagination-examples")
public class PaginationExampleController {

    // 실제로는 Service 주입
    // private final UserService userService;

    /**
     * 1. 기본 페이징 - Entity를 그대로 반환
     */
    @GetMapping("/users/basic")
    public ApiResponse<PageResponse<User>> getUsersBasic(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        // Page<User> page = userService.findAll(pageable);
        // return ApiResponse.success(PageResponse.of(page));

        // 예시 데이터 (실제로는 서비스 레이어에서 처리)
        Page<User> page = createMockUserPage(pageable);
        return ApiResponse.success(PageResponse.of(page));
    }

    /**
     * 2. DTO 변환과 함께 페이징
     */
    @GetMapping("/users/dto")
    public ApiResponse<PageResponse<UserResponse>> getUsersWithDto(Pageable pageable) {
        // Page<User> page = userService.findAll(pageable);
        // List<UserResponse> content = page.getContent().stream()
        //     .map(UserResponse::from)
        //     .toList();
        // return ApiResponse.success(PageResponse.of(page, content));

        Page<User> page = createMockUserPage(pageable);
        var content = page.getContent().stream()
                .map(user -> new UserResponse(user.getId(), user.getName(), user.getEmail()))
                .toList();
        return ApiResponse.success(PageResponse.of(page, content));
    }

    /**
     * 3. 검색 + 페이징
     */
    @GetMapping("/users/search")
    public ApiResponse<PageResponse<UserResponse>> searchUsers(
            String keyword,
            @PageableDefault(size = 20) Pageable pageable
    ) {
        // Page<User> page = userService.search(keyword, pageable);
        // var content = page.map(UserResponse::from).getContent();
        // return ApiResponse.success(PageResponse.of(page, content));

        Page<User> page = createMockUserPage(pageable);
        var content = page.getContent().stream()
                .map(user -> new UserResponse(user.getId(), user.getName(), user.getEmail()))
                .toList();
        return ApiResponse.success(PageResponse.of(page, content));
    }

    /**
     * 4. 커스텀 정렬 + 페이징
     */
    @GetMapping("/users/sorted")
    public ApiResponse<PageResponse<UserResponse>> getUsersSorted(
            @PageableDefault(
                    size = 10,
                    sort = {"createdAt", "id"},  // 다중 정렬
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        Page<User> page = createMockUserPage(pageable);
        var content = page.getContent().stream()
                .map(user -> new UserResponse(user.getId(), user.getName(), user.getEmail()))
                .toList();
        return ApiResponse.success(PageResponse.of(page, content));
    }

    // Mock 데이터 생성 (실제 프로젝트에서는 제거)
    private Page<User> createMockUserPage(Pageable pageable) {
        // 실제로는 Repository에서 조회
        return Page.empty();
    }

    // DTO 클래스들
    @Getter
    @RequiredArgsConstructor
    static class User {
        private final Long id;
        private final String name;
        private final String email;
    }

    @Getter
    @RequiredArgsConstructor
    static class UserResponse {
        private final Long id;
        private final String name;
        private final String email;

        public static UserResponse from(User user) {
            return new UserResponse(user.getId(), user.getName(), user.getEmail());
        }
    }
}
