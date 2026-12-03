package com.svfinal.main.comment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.svfinal.main.quiz.Quiz;
import com.svfinal.main.quiz.QuizList;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    // 단일 퀴즈 댓글 조회
    Page<Comment> findByQuiz(Quiz quiz, Pageable pageable);
    
    // 퀴즈 세트 댓글 조회
    Page<Comment> findByQuizList(QuizList quizList, Pageable pageable);

    // [관리자용] 댓글 내용 또는 작성자 닉네임으로 전체 검색
    @Query("SELECT c FROM Comment c WHERE c.content LIKE %:kw% OR c.author.nickname LIKE %:kw%")
    Page<Comment> findAllByKeywordForAdmin(@Param("kw") String kw, Pageable pageable);
}