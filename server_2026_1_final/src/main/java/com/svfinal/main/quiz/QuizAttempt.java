package com.svfinal.main.quiz;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

/**
 * 누구나(비회원 포함) 퀴즈를 푼 기록을 저장하고 통계를 내기 위한 엔티티입니다.
 */
@Entity
@Getter
@Setter
public class QuizAttempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Quiz quiz;

    // 비회원도 기록이 남아야 하므로 SiteUser user 속성을 삭제했습니다.

    private boolean isCorrect; // 정답 여부
    
    @Column(length = 500)
    private String submittedAnswer; // 사용자가 제출한 답안 (타입 통합 관리를 위해 String 사용)

    private LocalDateTime attemptDate = LocalDateTime.now();
}