package com.svfinal.main.quiz;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

/**
 * 주관식 퀴즈 자식 엔티티 클래스
 * 정답의 융통성을 위해 여러 표현을 복수 정답으로 인정할 수 있도록 컬렉션으로 관리합니다.
 */
@Entity
@DiscriminatorValue("SHORT")
@Getter
@Setter
public class ShortAnswerQuiz extends Quiz {

    @ElementCollection
    @CollectionTable(
        name = "quiz_short_answers", 
        joinColumns = @JoinColumn(name = "quiz_id")
    )
    @Column(name = "answer_text")
    private List<String> correctAnswers; // 단일 String에서 다중 List 구조로 변경

}