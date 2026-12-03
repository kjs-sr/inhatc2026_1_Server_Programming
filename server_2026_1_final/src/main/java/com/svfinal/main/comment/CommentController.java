package com.svfinal.main.comment;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.svfinal.main.quiz.Quiz;
import com.svfinal.main.quiz.QuizList;
import com.svfinal.main.quiz.QuizListService;
import com.svfinal.main.quiz.QuizService;
import com.svfinal.main.user.SiteUser;
import com.svfinal.main.user.SiteUserService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RequestMapping("/comment")
@RequiredArgsConstructor
@Controller
public class CommentController {

    private final CommentService commentService;
    private final QuizService quizService;
    private final QuizListService quizListService;
    private final SiteUserService siteUserService;

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/quiz/create/{id}")
    public String createQuizComment(
            @PathVariable("id") Long id, 
            @RequestParam("content") String content, 
            @RequestParam(value = "attemptId", required = false) Long attemptId,
            Principal principal,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        
        Quiz quiz = quizService.getQuiz(id);
        SiteUser author = siteUserService.getUser(principal.getName());
        commentService.createForQuiz(quiz, content, author);
        
        // 폼에서 릴레이 받은 attemptId가 있다면, 리다이렉트 후에도 결과창이 유지되도록 다시 Flash에 담습니다.
        if (attemptId != null) {
            redirectAttributes.addFlashAttribute("attemptId", attemptId);
        }
        
        // 이전 페이지(결과 페이지)로 돌아가기 위해 헤더의 Referer를 사용합니다.
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/quiz/solve/" + id);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/quizlist/create/{id}")
    public String createQuizListComment(
            @PathVariable("id") Long id, 
            @RequestParam("content") String content, 
            @RequestParam(value = "listAttemptId", required = false) Long listAttemptId,
            Principal principal,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        
        QuizList quizList = quizListService.getQuizList(id);
        SiteUser author = siteUserService.getUser(principal.getName());
        commentService.createForQuizList(quizList, content, author);
        
        // 폼에서 릴레이 받은 listAttemptId가 있다면, 다시 Flash에 담아줍니다.
        if (listAttemptId != null) {
            redirectAttributes.addFlashAttribute("listAttemptId", listAttemptId);
        }
        
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/quizlist/detail/" + id);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/delete/{id}")
    public String deleteComment(
            @PathVariable("id") Long id, 
            @RequestParam(value = "returnUrl", defaultValue = "/") String returnUrl,
            @RequestParam(value = "attemptId", required = false) Long attemptId,
            @RequestParam(value = "listAttemptId", required = false) Long listAttemptId,
            Principal principal,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {
        
        Comment comment = commentService.getComment(id);
        
        // 작성자 본인인지 확인
        if (!comment.getAuthor().getUserid().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "삭제 권한이 없습니다.");
        }
        
        commentService.delete(comment);
        
        // 삭제 이후에도 결과 페이지가 터지지 않도록 릴레이 파라미터를 복구합니다.
        if (attemptId != null) redirectAttributes.addFlashAttribute("attemptId", attemptId);
        if (listAttemptId != null) redirectAttributes.addFlashAttribute("listAttemptId", listAttemptId);
        
        // 폼에서 넘어온 returnUrl이 있으면 우선 사용하고, 없으면 Referer를 사용합니다.
        String referer = request.getHeader("Referer");
        if ("/".equals(returnUrl) && referer != null) {
            return "redirect:" + referer;
        }
        return "redirect:" + returnUrl;
    }
}