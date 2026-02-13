package com.example.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * API 공통 응답 포맷
 * 모든 API 응답은 이 형식을 따릅니다.
 *
 * @param <T> 응답 데이터 타입
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    /**
     * 응답 코드
     */
    private String code;

    /**
     * 응답 메시지
     */
    private String message;

    /**
     * 응답 데이터
     */
    private T data;

    /**
     * 응답 시간
     */
    private LocalDateTime timestamp;

    /**
     * 성공 응답 (데이터 있음)
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(
                ResultCode.SUCCESS.getCode(),
                ResultCode.SUCCESS.getMessage(),
                data,
                LocalDateTime.now()
        );
    }

    /**
     * 성공 응답 (데이터 없음)
     */
    public static <T> ApiResponse<T> success() {
        return new ApiResponse<>(
                ResultCode.SUCCESS.getCode(),
                ResultCode.SUCCESS.getMessage(),
                null,
                LocalDateTime.now()
        );
    }

    /**
     * 성공 응답 (커스텀 메시지)
     */
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(
                ResultCode.SUCCESS.getCode(),
                message,
                data,
                LocalDateTime.now()
        );
    }

    /**
     * 실패 응답
     */
    public static <T> ApiResponse<T> fail(ResultCode resultCode) {
        return new ApiResponse<>(
                resultCode.getCode(),
                resultCode.getMessage(),
                null,
                LocalDateTime.now()
        );
    }

    /**
     * 실패 응답 (커스텀 메시지)
     */
    public static <T> ApiResponse<T> fail(ResultCode resultCode, String message) {
        return new ApiResponse<>(
                resultCode.getCode(),
                message,
                null,
                LocalDateTime.now()
        );
    }

    /**
     * 실패 응답 (커스텀 코드 및 메시지)
     */
    public static <T> ApiResponse<T> fail(String code, String message) {
        return new ApiResponse<>(
                code,
                message,
                null,
                LocalDateTime.now()
        );
    }
}
