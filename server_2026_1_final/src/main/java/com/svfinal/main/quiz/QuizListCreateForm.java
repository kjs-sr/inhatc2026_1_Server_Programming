package com.svfinal.main.quiz;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 퀴즈 세트(리스트) 생성 검증용 폼
 */
@Getter
@Setter
public class QuizListCreateForm {

    @NotEmpty(message = "세트 제목을 입력해주세요.")
    private String title;

    private String description;
    
    private String keyword;

    // 사용자가 폼에서 스위치로 설정할 숨김 여부
    private boolean hidden;
    
    // [신규] 사용자가 폼에서 스위치로 설정할 랜덤 순서 여부
    private boolean randomOrder;

    // 세트에 포함시키기 위해 사용자가 체크한 단일 퀴즈들의 ID 목록
    private List<Long> quizIds;
}