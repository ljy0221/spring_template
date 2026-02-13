package com.example.controller;

import com.example.common.response.ApiResponse;
import com.example.common.response.ResultCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * ApiResponse 사용 예제
 */
@RestController
@RequestMapping("/api/examples")
public class ExampleController {

    /**
     * 1. 성공 응답 - 데이터 포함
     */
    @GetMapping("/users/{id}")
    public ApiResponse<UserResponse> getUser(@PathVariable Long id) {
        UserResponse user = new UserResponse(id, "홍길동", "hong@example.com");
        return ApiResponse.success(user);
    }

    /**
     * 2. 성공 응답 - 리스트 데이터
     */
    @GetMapping("/users")
    public ApiResponse<List<UserResponse>> getUsers() {
        List<UserResponse> users = List.of(
                new UserResponse(1L, "홍길동", "hong@example.com"),
                new UserResponse(2L, "김철수", "kim@example.com")
        );
        return ApiResponse.success(users);
    }

    /**
     * 3. 성공 응답 - 데이터 없음 (삭제, 업데이트 등)
     */
    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable Long id) {
        // 삭제 로직...
        return ApiResponse.success();
    }

    /**
     * 4. 생성 성공 응답
     */
    @PostMapping("/users")
    public ApiResponse<UserResponse> createUser(@RequestBody CreateUserRequest request) {
        UserResponse user = new UserResponse(1L, request.getName(), request.getEmail());
        return ApiResponse.success("사용자가 생성되었습니다", user);
    }

    /**
     * 5. 실패 응답 - 비즈니스 로직 에러
     */
    @PostMapping("/login")
    public ApiResponse<Void> login(@RequestBody LoginRequest request) {
        // 로그인 검증 로직...
        boolean isValid = false; // 예시

        if (!isValid) {
            return ApiResponse.fail(ResultCode.INVALID_PASSWORD);
        }

        return ApiResponse.success();
    }

    /**
     * 6. 실패 응답 - 커스텀 메시지
     */
    @GetMapping("/products/{id}")
    public ApiResponse<ProductResponse> getProduct(@PathVariable Long id) {
        // 상품 조회 로직...
        boolean exists = false; // 예시

        if (!exists) {
            return ApiResponse.fail(
                    ResultCode.NOT_FOUND,
                    "ID " + id + "에 해당하는 상품을 찾을 수 없습니다"
            );
        }

        ProductResponse product = new ProductResponse(id, "상품명", 10000);
        return ApiResponse.success(product);
    }

    // DTO 클래스들
    @Getter
    @RequiredArgsConstructor
    static class UserResponse {
        private final Long id;
        private final String name;
        private final String email;
    }

    @Getter
    @RequiredArgsConstructor
    static class ProductResponse {
        private final Long id;
        private final String name;
        private final Integer price;
    }

    @Getter
    static class CreateUserRequest {
        private String name;
        private String email;
    }

    @Getter
    static class LoginRequest {
        private String email;
        private String password;
    }
}
