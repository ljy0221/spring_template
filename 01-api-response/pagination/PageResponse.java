package com.example.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 페이징 응답 포맷
 * Spring Data JPA의 Page 객체를 클라이언트 친화적인 형식으로 변환
 *
 * @param <T> 응답 데이터 타입
 */
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PageResponse<T> {

    /**
     * 실제 데이터 리스트
     */
    private List<T> content;

    /**
     * 페이징 메타데이터
     */
    private PageInfo pageInfo;

    /**
     * Spring Data JPA Page 객체로부터 PageResponse 생성
     */
    public static <T> PageResponse<T> of(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                PageInfo.of(page)
        );
    }

    /**
     * DTO 변환과 함께 PageResponse 생성
     */
    public static <T, R> PageResponse<R> of(Page<T> page, List<R> content) {
        return new PageResponse<>(
                content,
                PageInfo.of(page)
        );
    }

    /**
     * 페이징 메타정보
     */
    @Getter
    @AllArgsConstructor(access = AccessLevel.PRIVATE)
    public static class PageInfo {
        /**
         * 현재 페이지 번호 (0부터 시작)
         */
        private int page;

        /**
         * 페이지당 항목 수
         */
        private int size;

        /**
         * 전체 항목 수
         */
        private long totalElements;

        /**
         * 전체 페이지 수
         */
        private int totalPages;

        /**
         * 첫 페이지 여부
         */
        private boolean first;

        /**
         * 마지막 페이지 여부
         */
        private boolean last;

        /**
         * 비어있는 페이지 여부
         */
        private boolean empty;

        public static PageInfo of(Page<?> page) {
            return new PageInfo(
                    page.getNumber(),
                    page.getSize(),
                    page.getTotalElements(),
                    page.getTotalPages(),
                    page.isFirst(),
                    page.isLast(),
                    page.isEmpty()
            );
        }
    }
}
