package com.svfinal.main.quiz;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import com.svfinal.main.comment.Comment;
import com.svfinal.main.comment.CommentService;
import org.springframework.data.domain.Page;

@RequiredArgsConstructor
@Controller
@RequestMapping("/quiz")
public class QuizController {

    private final QuizService quizService;
    private final CommentService commentService; // 댓글 서비스 주입

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/create")
    public String createQuiz(QuizCreateForm quizCreateForm) {
        quizCreateForm.setQuizType("MULTIPLE"); 
        return "quiz_form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/create")
    public String createQuiz(@Valid QuizCreateForm quizCreateForm, BindingResult bindingResult, Principal principal) {
        if (bindingResult.hasErrors()) {
            return "quiz_form";
        }
        
        quizService.create(quizCreateForm, principal.getName());
        return "redirect:/"; 
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/api/create")
    @ResponseBody
    public ResponseEntity<?> createQuizApi(@Valid QuizCreateForm quizCreateForm, BindingResult bindingResult, Principal principal) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body("입력값이 올바르지 않습니다. 필수 항목을 확인해주세요.");
        }
        
        Quiz createdQuiz = quizService.create(quizCreateForm, principal.getName());
        
        Map<String, Object> response = new HashMap<>();
        response.put("id", createdQuiz.getId());
        response.put("content", createdQuiz.getContent());
        
        String typeStr = "단답형";
        if (createdQuiz instanceof MultipleChoiceQuiz) typeStr = "선택형";
        else if (createdQuiz instanceof OxQuiz) typeStr = "O/X형";
        response.put("type", typeStr);
        
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/edit/{id}")
    public String editQuiz(QuizCreateForm quizCreateForm, @PathVariable("id") Long id, Principal principal, Model model) {
        Quiz quiz = quizService.getQuiz(id);
        
        if (!quiz.getCreateBy().getUserid().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수정 권한이 없습니다.");
        }
        
        quizCreateForm.setContent(quiz.getContent());
        quizCreateForm.setKeyword(quiz.getKeyword());
        quizCreateForm.setHidden(quiz.isHidden());

        if (quiz instanceof MultipleChoiceQuiz) {
            quizCreateForm.setQuizType("MULTIPLE");
            MultipleChoiceQuiz mq = (MultipleChoiceQuiz) quiz;
            quizCreateForm.setOptions(mq.getOptions());
            quizCreateForm.setCorrectOptionIndex(mq.getCorrectOptionIndex());
        } else if (quiz instanceof ShortAnswerQuiz) {
            quizCreateForm.setQuizType("SHORT");
            ShortAnswerQuiz sq = (ShortAnswerQuiz) quiz;
            quizCreateForm.setCorrectAnswer(String.join(", ", sq.getCorrectAnswers()));
        } else if (quiz instanceof OxQuiz) {
            quizCreateForm.setQuizType("OX");
            OxQuiz oq = (OxQuiz) quiz;
            quizCreateForm.setAnswerOx(oq.isTrue());
        }
        
        model.addAttribute("quizId", id);
        return "quiz_edit_form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/edit/{id}")
    public String editQuiz(@Valid QuizCreateForm quizCreateForm, BindingResult bindingResult, 
                           Principal principal, @PathVariable("id") Long id, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("quizId", id);
            return "quiz_edit_form";
        }
        
        Quiz quiz = quizService.getQuiz(id);
        if (!quiz.getCreateBy().getUserid().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수정 권한이 없습니다.");
        }
        
        quizService.modify(quiz, quizCreateForm);
        return "redirect:/user/mypage?tab=quizzes"; 
    }

    @GetMapping("/solve/{id}")
    public String solveQuiz(@PathVariable("id") Long id, Model model, QuizAnswerForm quizAnswerForm) {
        Quiz quiz = quizService.getQuiz(id);
        model.addAttribute("quiz", quiz);
        return "quiz_solve";
    }

    @PostMapping("/solve/{id}")
    public String processAnswer(@PathVariable("id") Long id, @Valid QuizAnswerForm quizAnswerForm, BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        Quiz quiz = quizService.getQuiz(id);
        if (bindingResult.hasErrors()) {
            model.addAttribute("quiz", quiz);
            return "quiz_solve";
        }

        boolean isCorrect = quizService.checkAnswer(quiz, quizAnswerForm.getAnswer());
        QuizAttempt attempt = quizService.saveAttempt(quiz, isCorrect, quizAnswerForm.getAnswer());
        
        redirectAttributes.addFlashAttribute("attemptId", attempt.getId());
        
        return "redirect:/quiz/result/" + id;
    }

    @GetMapping("/result/{id}")
    public String quizResult(@PathVariable("id") Long id, 
                             @RequestParam(value = "commentPage", defaultValue = "0") int commentPage,
                             @RequestParam(value = "attemptId", required = false) Long queryAttemptId,
                             Model model, RedirectAttributes redirectAttributes) {
                             
        // Redirect 플래시 속성 혹은 쿼리 파라미터에서 attemptId를 획득하여 유실 방지
        Long attemptId = (Long) model.getAttribute("attemptId");
        if (attemptId == null) {
            attemptId = queryAttemptId;
        }

        if (attemptId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "정상적인 경로로 퀴즈를 먼저 풀어주세요.");
            return "redirect:/quiz/solve/" + id;
        }

        Quiz quiz = quizService.getQuiz(id);
        
        long totalAttempts = quizService.getTotalAttempts(quiz);
        long correctAttempts = quizService.getCorrectAttempts(quiz);
        double correctRate = totalAttempts > 0 ? ((double) correctAttempts / totalAttempts) * 100 : 0.0;

        model.addAttribute("quiz", quiz);
        model.addAttribute("totalAttempts", totalAttempts);
        model.addAttribute("correctRate", Math.round(correctRate * 10) / 10.0);

        QuizAttempt attempt = quizService.getAttempt(attemptId);
        model.addAttribute("attempt", attempt);

        // 댓글 페이징 처리 추가
        Page<Comment> commentPaging = commentService.getListForQuiz(quiz, commentPage);
        model.addAttribute("commentPaging", commentPaging);
        
        // 페이지 이동 시 attemptId 파라미터 유지를 위해 모델에 명시적 추가
        model.addAttribute("attemptId", attemptId);

        return "quiz_result";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/deleteMulti")
    public String deleteMultiQuizzes(@RequestParam(value = "quizIds", required = false) List<Long> quizIds, Principal principal) {
        if (quizIds != null && !quizIds.isEmpty()) {
            quizService.deleteMulti(quizIds, principal.getName());
        }
        return "redirect:/user/mypage?tab=quizzes";
    }
}