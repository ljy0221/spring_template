package com.example.controller;

import com.example.common.exception.BusinessException;
import com.example.common.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 예외 처리 사용 예제
 */
@RestController
@RequestMapping("/api/exception-examples")
public class ExceptionExampleController {

    /**
     * 1. Validation 예외 (@Valid)
     * 잘못된 입력값을 전송하면 MethodArgumentNotValidException 발생
     */
    @PostMapping("/users")
    public ApiResponse<String> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ApiResponse.success("사용자 생성 성공");
    }

    /**
     * 2. IllegalArgumentException
     */
    @GetMapping("/users/{id}")
    public ApiResponse<String> getUser(@PathVariable Long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID는 양수여야 합니다");
        }
        return ApiResponse.success("사용자 조회 성공");
    }

    /**
     * 3. BusinessException (기본)
     */
    @PostMapping("/login")
    public ApiResponse<String> login(@RequestBody LoginRequest request) {
        // 비즈니스 로직 검증
        if (!"test@example.com".equals(request.getEmail())) {
            throw new BusinessException("1003", "사용자를 찾을 수 없습니다");
        }

        if (!"password123".equals(request.getPassword())) {
            throw new BusinessException("1004", "비밀번호가 일치하지 않습니다");
        }

        return ApiResponse.success("로그인 성공");
    }

    /**
     * 4. BusinessException with Details (추가 정보 포함)
     */
    @PostMapping("/payments")
    public ApiResponse<String> processPayment(@RequestBody PaymentRequest request) {
        int currentBalance = 10000;
        int requiredAmount = request.getAmount();

        if (currentBalance < requiredAmount) {
            throw new BusinessException(
                    "1007",
                    "잔액이 부족합니다",
                    Map.of(
                            "currentBalance", currentBalance,
                            "requiredAmount", requiredAmount,
                            "shortage", requiredAmount - currentBalance
                    )
            );
        }

        return ApiResponse.success("결제 성공");
    }

    /**
     * 5. BusinessException with Builder Pattern
     */
    @PostMapping("/orders")
    public ApiResponse<String> createOrder(@RequestBody OrderRequest request) {
        boolean outOfStock = true; // 예시

        if (outOfStock) {
            throw new BusinessException("1008", "품절된 상품입니다")
                    .addDetail("productId", request.getProductId())
                    .addDetail("requestedQuantity", request.getQuantity())
                    .addDetail("availableQuantity", 0);
        }

        return ApiResponse.success("주문 성공");
    }

    /**
     * 6. 지원하지 않는 HTTP 메서드
     * POST로만 호출 가능, GET으로 호출 시 HttpRequestMethodNotSupportedException 발생
     */
    @PostMapping("/post-only")
    public ApiResponse<String> postOnlyEndpoint() {
        return ApiResponse.success("POST 요청 성공");
    }

    /**
     * 7. 타입 불일치
     * /api/exception-examples/type-mismatch/abc 호출 시 MethodArgumentTypeMismatchException 발생
     */
    @GetMapping("/type-mismatch/{id}")
    public ApiResponse<String> typeMismatch(@PathVariable Long id) {
        return ApiResponse.success("ID: " + id);
    }

    /**
     * 8. 필수 파라미터 누락
     * ?name 없이 호출 시 MissingServletRequestParameterException 발생
     */
    @GetMapping("/required-param")
    public ApiResponse<String> requiredParam(@RequestParam String name) {
        return ApiResponse.success("Hello, " + name);
    }

    /**
     * 9. 일반적인 예외 (최상위 Exception)
     */
    @GetMapping("/server-error")
    public ApiResponse<String> serverError() {
        // 의도적인 예외 발생
        throw new RuntimeException("예상치 못한 오류 발생");
    }

    // DTO 클래스들
    @Getter
    @Setter
    static class CreateUserRequest {
        @NotBlank(message = "이름은 필수입니다")
        @Size(min = 2, max = 50, message = "이름은 2자 이상 50자 이하여야 합니다")
        private String name;

        @NotBlank(message = "이메일은 필수입니다")
        @Email(message = "올바른 이메일 형식이 아닙니다")
        private String email;

        @NotBlank(message = "비밀번호는 필수입니다")
        @Size(min = 8, message = "비밀번호는 8자 이상이어야 합니다")
        private String password;
    }

    @Getter
    @Setter
    static class LoginRequest {
        private String email;
        private String password;
    }

    @Getter
    @Setter
    static class PaymentRequest {
        private int amount;
    }

    @Getter
    @Setter
    static class OrderRequest {
        private Long productId;
        private int quantity;
    }
}
