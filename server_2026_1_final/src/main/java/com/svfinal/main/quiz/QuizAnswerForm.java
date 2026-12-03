package com.svfinal.main.quiz;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

/**
 * 퀴즈 풀이 화면에서 사용자가 제출한 정답을 받는 폼
 */
@Getter
@Setter
public class QuizAnswerForm {
    
    @NotEmpty(message = "정답을 입력 또는 선택해 주세요.")
    private String answer;
}