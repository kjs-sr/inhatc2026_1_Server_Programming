package com.svfinal.main.quiz;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * 퀴즈 세트(QuizList)에 속한 개별 단일 퀴즈(Quiz)들을 연결해주는 브릿지 엔티티
 */
@Entity
@Getter
@Setter
public class QuizListItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_list_id")
    private QuizList quizList;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "quiz_id")
    private Quiz quiz;

    // 세트 내에서의 문제 순서
    private int listOrder;
}