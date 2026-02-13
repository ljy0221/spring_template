package com.example.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.validation.FieldError;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 상세 에러 응답 포맷
 * Global Exception Handler와 함께 사용됩니다.
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * 에러 코드
     */
    private String code;

    /**
     * 에러 메시지
     */
    private String message;

    /**
     * HTTP 상태 코드
     */
    private int status;

    /**
     * 에러 발생 시각
     */
    private LocalDateTime timestamp;

    /**
     * 요청 경로
     */
    private String path;

    /**
     * Validation 에러 상세 정보 (필드별)
     */
    private List<FieldErrorDetail> fieldErrors;

    /**
     * 추가 에러 정보
     */
    private Map<String, Object> details;

    /**
     * 기본 에러 응답 생성
     */
    public static ErrorResponse of(String code, String message, int status, String path) {
        return new ErrorResponse(
                code,
                message,
                status,
                LocalDateTime.now(),
                path,
                null,
                null
        );
    }

    /**
     * Validation 에러 응답 생성
     */
    public static ErrorResponse of(
            String code,
            String message,
            int status,
            String path,
            List<FieldError> fieldErrors
    ) {
        return new ErrorResponse(
                code,
                message,
                status,
                LocalDateTime.now(),
                path,
                fieldErrors.stream()
                        .map(FieldErrorDetail::of)
                        .collect(Collectors.toList()),
                null
        );
    }

    /**
     * 추가 정보를 포함한 에러 응답 생성
     */
    public static ErrorResponse of(
            String code,
            String message,
            int status,
            String path,
            Map<String, Object> details
    ) {
        return new ErrorResponse(
                code,
                message,
                status,
                LocalDateTime.now(),
                path,
                null,
                details
        );
    }

    /**
     * 필드 에러 상세 정보
     */
    @Getter
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    public static class FieldErrorDetail {
        /**
         * 에러가 발생한 필드명
         */
        private String field;

        /**
         * 거부된 값
         */
        private Object rejectedValue;

        /**
         * 에러 메시지
         */
        private String message;

        public static FieldErrorDetail of(FieldError fieldError) {
            return new FieldErrorDetail(
                    fieldError.getField(),
                    fieldError.getRejectedValue(),
                    fieldError.getDefaultMessage()
            );
        }

        /**
         * 거부된 값 없이 생성 (보안상 민감한 정보 제외)
         */
        public static FieldErrorDetail ofWithoutValue(FieldError fieldError) {
            return new FieldErrorDetail(
                    fieldError.getField(),
                    null,
                    fieldError.getDefaultMessage()
            );
        }
    }
}
