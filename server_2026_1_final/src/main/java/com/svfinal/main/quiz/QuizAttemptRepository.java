package com.svfinal.main.quiz;

import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    
    // 특정 퀴즈의 전체 도전 횟수
    long countByQuiz(Quiz quiz);
    
    // 특정 퀴즈의 정답 횟수 통계용
    long countByQuizAndIsCorrect(Quiz quiz, boolean isCorrect);
}