package com.svfinal.main.quiz;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * 사용자가 퀴즈 세트 전체를 풀고 난 후의 최종 결과(통계용)를 저장하는 엔티티
 */
@Entity
@Getter
@Setter
public class QuizListAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_list_id")
    private QuizList quizList;

    private int correctCount; // 맞춘 개수
    private int totalCount;   // 전체 개수
    
    @Column(nullable = false)
    private double scoreRatio; // 정답률 (순위 계산을 위해 저장)

    private LocalDateTime attemptDate = LocalDateTime.now();
}