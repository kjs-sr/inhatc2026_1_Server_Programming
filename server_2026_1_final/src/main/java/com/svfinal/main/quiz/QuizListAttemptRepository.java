package com.svfinal.main.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizListAttemptRepository extends JpaRepository<QuizListAttempt, Long> {
    
    // 특정 퀴즈 세트의 전체 시도 횟수
    long countByQuizList(QuizList quizList);
    
    // 특정 점수 비율(Score Ratio)보다 높은 점수를 받은 사람의 수 (상위 % 계산용)
    long countByQuizListAndScoreRatioGreaterThan(QuizList quizList, double scoreRatio);
}