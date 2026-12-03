package com.svfinal.main.quiz;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 퀴즈 생성 시 뷰(View)로부터 입력 데이터를 검증하고 전달받는 폼 클래스입니다.
 */
@Getter
@Setter
public class QuizCreateForm {

    @NotEmpty(message = "문제 내용을 입력해주세요.")
    private String content;

    @NotEmpty(message = "퀴즈 유형을 선택해주세요.")
    private String quizType; // MULTIPLE, SHORT, OX

    private String keyword;
    
    private boolean hidden;

    // --- 객관식(MULTIPLE) 전용 필드 ---
    // 뷰에서 options[0] 형태로 바인딩될 때 Null 에러 방지를 위해 4개의 빈 문자열로 사전 초기화
    private List<String> options = new ArrayList<>(Arrays.asList("", "", "", ""));
    private Integer correctOptionIndex;

    // --- 단답형(SHORT) 전용 필드 ---
    private String correctAnswer;

    // --- O/X형(OX) 전용 필드 ---
    private Boolean answerOx; // Lombok의 boolean getter 명칭 충돌을 피하기 위해 이름을 조정했습니다.
}