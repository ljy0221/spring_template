package com.example.common.response;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * API 응답 코드 정의
 * 프로젝트에 맞게 코드를 추가/수정하여 사용하세요.
 */
@Getter
@RequiredArgsConstructor
public enum ResultCode {

    // 성공
    SUCCESS("200", "성공"),
    CREATED("201", "생성됨"),

    // 클라이언트 에러 (4xx)
    BAD_REQUEST("400", "잘못된 요청"),
    UNAUTHORIZED("401", "인증 필요"),
    FORBIDDEN("403", "권한 없음"),
    NOT_FOUND("404", "리소스를 찾을 수 없음"),
    METHOD_NOT_ALLOWED("405", "허용되지 않은 메서드"),
    CONFLICT("409", "리소스 충돌"),
    VALIDATION_ERROR("422", "유효성 검증 실패"),

    // 서버 에러 (5xx)
    INTERNAL_SERVER_ERROR("500", "서버 내부 오류"),
    SERVICE_UNAVAILABLE("503", "서비스 사용 불가"),

    // 비즈니스 에러 (사용자 정의)
    DUPLICATE_EMAIL("1001", "이미 사용 중인 이메일입니다"),
    DUPLICATE_USERNAME("1002", "이미 사용 중인 사용자명입니다"),
    USER_NOT_FOUND("1003", "사용자를 찾을 수 없습니다"),
    INVALID_PASSWORD("1004", "비밀번호가 일치하지 않습니다"),
    EXPIRED_TOKEN("1005", "만료된 토큰입니다"),
    INVALID_TOKEN("1006", "유효하지 않은 토큰입니다"),
    INSUFFICIENT_BALANCE("1007", "잔액이 부족합니다"),
    PRODUCT_OUT_OF_STOCK("1008", "품절된 상품입니다");

    private final String code;
    private final String message;
}
