package com.svfinal.main.comment;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.svfinal.main.quiz.Quiz;
import com.svfinal.main.quiz.QuizList;
import com.svfinal.main.user.SiteUser;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class CommentService {

    private final CommentRepository commentRepository;

    public Comment createForQuiz(Quiz quiz, String content, SiteUser author) {
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setCreateDate(LocalDateTime.now());
        comment.setQuiz(quiz);
        comment.setAuthor(author);
        return commentRepository.save(comment);
    }

    public Comment createForQuizList(QuizList quizList, String content, SiteUser author) {
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setCreateDate(LocalDateTime.now());
        comment.setQuizList(quizList);
        comment.setAuthor(author);
        return commentRepository.save(comment);
    }

    public Comment getComment(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("해당 댓글을 찾을 수 없습니다."));
    }

    public void delete(Comment comment) {
        commentRepository.delete(comment);
    }

    // 단일 퀴즈 댓글 페이징 조회
    public Page<Comment> getListForQuiz(Quiz quiz, int page) {
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(Sort.Order.desc("createDate"));
        Pageable pageable = PageRequest.of(page, 5, Sort.by(sorts));
        return commentRepository.findByQuiz(quiz, pageable);
    }

    // 퀴즈 세트 댓글 페이징 조회
    public Page<Comment> getListForQuizList(QuizList quizList, int page) {
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(Sort.Order.desc("createDate"));
        Pageable pageable = PageRequest.of(page, 5, Sort.by(sorts));
        return commentRepository.findByQuizList(quizList, pageable);
    }

    // [관리자용] 모든 댓글 페이징 조회 (검색어 포함)
    public Page<Comment> getAdminList(int page, String kw) {
        List<Sort.Order> sorts = new ArrayList<>();
        sorts.add(Sort.Order.desc("createDate"));
        Pageable pageable = PageRequest.of(page, 10, Sort.by(sorts));

        if (kw == null || kw.trim().isEmpty()) {
            return commentRepository.findAll(pageable);
        }
        return commentRepository.findAllByKeywordForAdmin(kw, pageable);
    }
}