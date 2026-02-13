package com.example.common.exception;

import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

/**
 * 비즈니스 로직 예외
 * 프로젝트의 비즈니스 규칙 위반 시 발생시키는 커스텀 예외입니다.
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 에러 코드 (ResultCode 또는 커스텀 코드)
     */
    private final String errorCode;

    /**
     * 추가 상세 정보
     */
    private final Map<String, Object> details;

    /**
     * 기본 생성자
     */
    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
        this.details = new HashMap<>();
    }

    /**
     * 추가 정보를 포함한 생성자
     */
    public BusinessException(String errorCode, String message, Map<String, Object> details) {
        super(message);
        this.errorCode = errorCode;
        this.details = details != null ? details : new HashMap<>();
    }

    /**
     * 원인(cause)을 포함한 생성자
     */
    public BusinessException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.details = new HashMap<>();
    }

    /**
     * 추가 정보 설정
     */
    public BusinessException addDetail(String key, Object value) {
        this.details.put(key, value);
        return this;
    }

    /**
     * 여러 추가 정보 설정
     */
    public BusinessException addDetails(Map<String, Object> details) {
        if (details != null) {
            this.details.putAll(details);
        }
        return this;
    }
}
