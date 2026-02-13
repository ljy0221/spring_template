package com.example.controller;

import com.example.common.response.ApiResponse;
import com.example.security.jwt.JwtTokenProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * 인증 컨트롤러
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordEncoder passwordEncoder;
    // private final UserService userService;  // 실제 프로젝트에서는 Service 주입

    /**
     * 로그인
     */
    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        // 1. 사용자 인증
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // 2. SecurityContext에 인증 정보 설정
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. JWT 토큰 생성
        String accessToken = jwtTokenProvider.createAccessToken(authentication);
        String refreshToken = jwtTokenProvider.createRefreshToken(authentication);

        // 4. Refresh Token은 DB나 Redis에 저장 (실제 프로젝트)
        // refreshTokenService.save(authentication.getName(), refreshToken);

        return ApiResponse.success(new TokenResponse(accessToken, refreshToken));
    }

    /**
     * 회원가입
     */
    @PostMapping("/signup")
    public ApiResponse<String> signup(@Valid @RequestBody SignupRequest request) {
        // 실제 프로젝트에서는 UserService를 통해 회원가입 처리
        // userService.signup(request);

        // 비밀번호 암호화 예시
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        return ApiResponse.success("회원가입이 완료되었습니다");
    }

    /**
     * Access Token 재발급
     */
    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        // 1. Refresh Token 유효성 검증
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new IllegalArgumentException("유효하지 않은 Refresh Token입니다");
        }

        // 2. DB나 Redis에서 Refresh Token 확인 (실제 프로젝트)
        // if (!refreshTokenService.exists(refreshToken)) {
        //     throw new IllegalArgumentException("만료되거나 존재하지 않는 Refresh Token입니다");
        // }

        // 3. 새로운 Access Token 생성
        String username = jwtTokenProvider.getUsername(refreshToken);
        String authorities = jwtTokenProvider.getAuthorities(refreshToken);

        Authentication authentication = new UsernamePasswordAuthenticationToken(
                username, null, null
        );

        String newAccessToken = jwtTokenProvider.createAccessToken(authentication);

        return ApiResponse.success(new TokenResponse(newAccessToken, refreshToken));
    }

    /**
     * 로그아웃
     */
    @PostMapping("/logout")
    public ApiResponse<String> logout(@RequestHeader("Authorization") String authorization) {
        // 실제 프로젝트에서는 Refresh Token을 DB/Redis에서 삭제
        // String username = SecurityContextHolder.getContext().getAuthentication().getName();
        // refreshTokenService.delete(username);

        // Access Token은 블랙리스트에 추가하거나, 만료 시간까지 기다림
        return ApiResponse.success("로그아웃되었습니다");
    }

    /**
     * 현재 사용자 정보 조회
     */
    @GetMapping("/me")
    public ApiResponse<String> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return ApiResponse.success(authentication.getName());
    }

    // DTO 클래스들
    @Getter
    @Setter
    static class LoginRequest {
        @NotBlank(message = "이메일은 필수입니다")
        @Email(message = "올바른 이메일 형식이 아닙니다")
        private String email;

        @NotBlank(message = "비밀번호는 필수입니다")
        private String password;
    }

    @Getter
    @Setter
    static class SignupRequest {
        @NotBlank(message = "이름은 필수입니다")
        private String name;

        @NotBlank(message = "이메일은 필수입니다")
        @Email(message = "올바른 이메일 형식이 아닙니다")
        private String email;

        @NotBlank(message = "비밀번호는 필수입니다")
        private String password;
    }

    @Getter
    @Setter
    static class RefreshTokenRequest {
        @NotBlank(message = "Refresh Token은 필수입니다")
        private String refreshToken;
    }

    @Getter
    @RequiredArgsConstructor
    static class TokenResponse {
        private final String accessToken;
        private final String refreshToken;
    }
}
