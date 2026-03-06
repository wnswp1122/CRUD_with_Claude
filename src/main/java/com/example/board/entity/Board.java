package com.example.board.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "board")
@Getter
@Setter
@NoArgsConstructor
@EntityListeners(AuditingEntityListener.class)  // JPA Auditing 활성화
public class Board {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "제목을 입력해주세요.")
    @Column(nullable = false, length = 200)
    private String title;

    @NotBlank(message = "작성자를 입력해주세요.")
    @Column(nullable = false, length = 50)
    private String author;

    @NotBlank(message = "내용을 입력해주세요.")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public void updateFrom(Board other) {
        this.title = other.title;
        this.author = other.author;
        this.content = other.content;
    }
}
