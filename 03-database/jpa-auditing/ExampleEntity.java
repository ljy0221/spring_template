package com.example.domain;

import com.example.common.entity.BaseEntity;
import com.example.common.entity.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * BaseEntity 사용 예제
 */

// 1. BaseEntity 사용 예제 (생성일시, 수정일시, 생성자, 수정자 모두 필요)
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false)
    private String password;

    // 생성자, 비즈니스 로직 등...
    public User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // createdAt, updatedAt, createdBy, updatedBy는
    // BaseEntity에서 자동으로 관리됩니다.
}

// 2. BaseTimeEntity 사용 예제 (생성일시, 수정일시만 필요)
@Entity
@Table(name = "posts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class Post extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User author;

    public Post(String title, String content, User author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    // createdAt, updatedAt은 BaseTimeEntity에서 자동으로 관리됩니다.
}

// 3. BaseEntity를 사용하지 않는 예제 (시간 정보가 필요 없는 경우)
@Entity
@Table(name = "categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(length = 255)
    private String description;

    public Category(String name, String description) {
        this.name = name;
        this.description = description;
    }

    // BaseEntity를 상속받지 않으면 Auditing 기능을 사용하지 않습니다.
}
