package com.svfinal.main.quiz;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.svfinal.main.user.SiteUser;
import com.svfinal.main.comment.Comment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OrderBy;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public abstract class Quiz {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
	
	@Column(nullable = false, length = 1000)
	private String content;
	
	@ManyToOne
    private SiteUser createBy;
	
	@Column(nullable = false)
    private LocalDateTime createDate = LocalDateTime.now();
	
	@Column(nullable = false)
    private boolean hidden = false;
	
	@Column(nullable = true, length = 255)
    private String keyword;

    // 퀴즈와 댓글 1:N 양방향 연결 (퀴즈 삭제 시 댓글 연쇄 삭제)
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.REMOVE)
    @OrderBy("createDate DESC")
    private List<Comment> comments = new ArrayList<>();

    // [신규] 퀴즈 삭제 시 해당 퀴즈의 '시도 기록(QuizAttempt)' 연쇄 삭제
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.REMOVE)
    private List<QuizAttempt> attempts = new ArrayList<>();

    // [신규] 퀴즈 삭제 시 퀴즈 세트에 포함된 '연결 고리(QuizListItem)' 연쇄 삭제
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.REMOVE)
    private List<QuizListItem> quizListItems = new ArrayList<>();
}