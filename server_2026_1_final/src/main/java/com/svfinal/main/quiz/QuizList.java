package com.svfinal.main.quiz;

import com.svfinal.main.user.SiteUser;
import com.svfinal.main.comment.Comment;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 다수의 퀴즈를 묶는 퀴즈 세트(리스트) 엔티티 클래스
 */
@Entity
@Table(name = "quiz_list")
@Getter
@Setter
@NoArgsConstructor
public class QuizList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title; // 세트 제목

    @Column(nullable = true, length = 1000)
    private String description; // 세트 설명

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private SiteUser createBy; 

    // 세트에 포함된 개별 퀴즈 연결 항목 (세트 삭제 시 자동 연쇄 삭제됨)
    @OneToMany(mappedBy = "quizList", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuizListItem> items = new ArrayList<>();

    @Column(nullable = true, length = 255)
    private String keyword;

    @Column(nullable = true)
    private LocalDateTime createDate = LocalDateTime.now();

    // 퀴즈 세트 숨김 처리 속성
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean hidden = false;
    
    // 퀴즈 세트 풀이 시 랜덤 순서 출력 속성
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean randomOrder = false;

    // 퀴즈 세트와 댓글 1:N 양방향 연결
    @OneToMany(mappedBy = "quizList", cascade = CascadeType.REMOVE)
    @OrderBy("createDate DESC")
    private List<Comment> comments = new ArrayList<>();

    // [신규] 퀴즈 세트 삭제 시 해당 세트의 '시도 기록(QuizListAttempt)' 연쇄 삭제
    @OneToMany(mappedBy = "quizList", cascade = CascadeType.REMOVE)
    private List<QuizListAttempt> attempts = new ArrayList<>();
}