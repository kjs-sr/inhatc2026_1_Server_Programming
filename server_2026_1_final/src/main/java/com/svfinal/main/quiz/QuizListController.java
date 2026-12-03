package com.svfinal.main.quiz;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.svfinal.main.user.SiteUser;
import com.svfinal.main.user.SiteUserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.security.Principal;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.Comparator;

@RequiredArgsConstructor
@Controller
@RequestMapping("/quizlist")
public class QuizListController {

    private final QuizListService quizListService;
    private final QuizService quizService;
    private final SiteUserService siteUserService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/create")
    public String createForm(QuizListCreateForm quizListCreateForm, Principal principal, Model model) {
        SiteUser author = siteUserService.getUser(principal.getName());
        List<Quiz> myQuizzes = quizService.getAllByAuthor(author);
        model.addAttribute("myQuizzes", myQuizzes);
        model.addAttribute("quizCreateForm", new QuizCreateForm());
        return "quiz_list_form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/create")
    public String create(@Valid QuizListCreateForm quizListCreateForm, BindingResult bindingResult, Principal principal, Model model) {
        if (bindingResult.hasErrors()) {
            SiteUser author = siteUserService.getUser(principal.getName());
            model.addAttribute("myQuizzes", quizService.getAllByAuthor(author));
            model.addAttribute("quizCreateForm", new QuizCreateForm());
            return "quiz_list_form";
        }
        
        quizListService.create(quizListCreateForm, principal.getName());
        return "redirect:/user/mypage?tab=quizlists";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/deleteMulti")
    public String deleteMultiQuizLists(@RequestParam(value = "listIds", required = false) List<Long> listIds, Principal principal) {
        if (listIds != null && !listIds.isEmpty()) {
            quizListService.deleteMulti(listIds, principal.getName());
        }
        return "redirect:/user/mypage?tab=quizlists";
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping("/edit/{id}")
    public String editQuizList(QuizListCreateForm quizListCreateForm, @PathVariable("id") Long id, Principal principal, Model model) {
        QuizList quizList = quizListService.getQuizList(id);
        
        if (!quizList.getCreateBy().getUserid().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수정 권한이 없습니다.");
        }

        quizListCreateForm.setTitle(quizList.getTitle());
        quizListCreateForm.setDescription(quizList.getDescription());
        quizListCreateForm.setKeyword(quizList.getKeyword());
        quizListCreateForm.setHidden(quizList.isHidden());
        quizListCreateForm.setRandomOrder(quizList.isRandomOrder());

        List<Long> selectedIds = quizList.getItems().stream()
                .sorted(Comparator.comparing(QuizListItem::getListOrder))
                .map(item -> item.getQuiz().getId())
                .collect(Collectors.toList());
        quizListCreateForm.setQuizIds(selectedIds);

        SiteUser author = siteUserService.getUser(principal.getName());
        model.addAttribute("myQuizzes", quizService.getAllByAuthor(author));
        model.addAttribute("quizCreateForm", new QuizCreateForm());
        model.addAttribute("quizListId", id);

        return "quiz_list_edit_form";
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/edit/{id}")
    public String editQuizList(@Valid QuizListCreateForm quizListCreateForm, BindingResult bindingResult, 
                               @PathVariable("id") Long id, Principal principal, Model model) {
        if (bindingResult.hasErrors()) {
            SiteUser author = siteUserService.getUser(principal.getName());
            model.addAttribute("myQuizzes", quizService.getAllByAuthor(author));
            model.addAttribute("quizCreateForm", new QuizCreateForm());
            model.addAttribute("quizListId", id);
            return "quiz_list_edit_form";
        }

        QuizList quizList = quizListService.getQuizList(id);
        if (!quizList.getCreateBy().getUserid().equals(principal.getName())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수정 권한이 없습니다.");
        }

        quizListService.modify(quizList, quizListCreateForm);
        return "redirect:/user/mypage?tab=quizlists"; 
    }

    @GetMapping("/detail/{id}")
    public String detail(@PathVariable("id") Long id, Model model) {
        QuizList quizList = quizListService.getQuizList(id);
        model.addAttribute("quizList", quizList);
        return "quiz_list_detail";
    }

    @GetMapping("/solve/{id}")
    public String solveList(@PathVariable("id") Long id, 
                            @RequestParam(value = "step", defaultValue = "0") int step, 
                            Model model,
                            HttpServletRequest request,
                            RedirectAttributes redirectAttributes) { 
        HttpSession session = request.getSession();
        
        String stepKey = "list_" + id + "_step";
        String correctKey = "list_" + id + "_correct";
        String sequenceKey = "list_" + id + "_sequence";
        
        Integer sessionStep = (Integer) session.getAttribute(stepKey);

        QuizList quizList = quizListService.getQuizList(id);
        List<QuizListItem> rawItems = quizList.getItems();

        if (rawItems == null || rawItems.isEmpty()) {
            model.addAttribute("errorMessage", "이 세트에는 등록된 퀴즈가 없습니다.");
            model.addAttribute("quizList", quizList);
            return "quiz_list_detail";
        }

        if (sessionStep == null) {
            if (step == 0) {
                session.setAttribute(stepKey, 0);
                session.setAttribute(correctKey, 0);
                sessionStep = 0;
                
                List<QuizListItem> sequenceItems = new ArrayList<>(rawItems);
                if (quizList.isRandomOrder()) {
                    Collections.shuffle(sequenceItems);
                } else {
                    sequenceItems.sort(Comparator.comparing(QuizListItem::getListOrder));
                }
                List<Long> sequence = sequenceItems.stream().map(item -> item.getQuiz().getId()).collect(Collectors.toList());
                session.setAttribute(sequenceKey, sequence);
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "잘못된 접근입니다. 퀴즈를 처음부터 시작해주세요.");
                return "redirect:/quizlist/detail/" + id;
            }
        } else if (sessionStep != step) {
            redirectAttributes.addFlashAttribute("errorMessage", "비정상적인 이동이 감지되어 진행 중인 문제로 돌아왔습니다.");
            return "redirect:/quizlist/solve/" + id + "?step=" + sessionStep;
        }

        @SuppressWarnings("unchecked")
        List<Long> sequence = (List<Long>) session.getAttribute(sequenceKey);
        int correct = (Integer) session.getAttribute(correctKey);

        Long currentQuizId = sequence.get(step);
        Quiz currentQuiz = null;
        
        try {
            currentQuiz = (Quiz) org.hibernate.Hibernate.unproxy(quizService.getQuiz(currentQuizId));
        } catch (IllegalArgumentException e) {
            // [누락 복구] 퀴즈가 삭제되었을 때 에러 페이지(500)가 뜨지 않고 자연스럽게 초기화되도록 처리
            session.removeAttribute(stepKey);
            session.removeAttribute(correctKey);
            session.removeAttribute(sequenceKey);
            redirectAttributes.addFlashAttribute("errorMessage", "퀴즈 세트의 구성이 수정되어 진행 내역이 초기화되었습니다. 처음부터 다시 시작해 주세요.");
            return "redirect:/quizlist/detail/" + id;
        }
        
        String quizType = "";
        if (currentQuiz instanceof MultipleChoiceQuiz) quizType = "MULTIPLE";
        else if (currentQuiz instanceof ShortAnswerQuiz) quizType = "SHORT";
        else if (currentQuiz instanceof OxQuiz) quizType = "OX";
        
        model.addAttribute("quizList", quizList);
        model.addAttribute("quiz", currentQuiz);
        model.addAttribute("quizType", quizType);
        model.addAttribute("step", step);
        model.addAttribute("correctCount", correct);
        model.addAttribute("totalSteps", sequence.size());
        model.addAttribute("quizAnswerForm", new QuizAnswerForm());

        return "quiz_list_solve";
    }

    @PostMapping("/solve/{id}")
    public String processSolveList(@PathVariable("id") Long id,
                                   @RequestParam(value = "step", defaultValue = "0") int step,
                                   QuizAnswerForm quizAnswerForm,
                                   HttpServletRequest request,
                                   RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession();
        String stepKey = "list_" + id + "_step";
        String correctKey = "list_" + id + "_correct";
        String sequenceKey = "list_" + id + "_sequence";
        
        Integer sessionStep = (Integer) session.getAttribute(stepKey);
        if (sessionStep == null || sessionStep != step) {
            return "redirect:/quizlist/detail/" + id; 
        }

        @SuppressWarnings("unchecked")
        List<Long> sequence = (List<Long>) session.getAttribute(sequenceKey);
        QuizList quizList = quizListService.getQuizList(id);
        
        Long currentQuizId = sequence.get(step);
        Quiz currentQuiz = null;

        try {
            currentQuiz = (Quiz) org.hibernate.Hibernate.unproxy(quizService.getQuiz(currentQuizId));
        } catch (IllegalArgumentException e) {
            // [누락 복구] 제출 단계에서도 퀴즈 삭제 여부를 검증
            session.removeAttribute(stepKey);
            session.removeAttribute(correctKey);
            session.removeAttribute(sequenceKey);
            redirectAttributes.addFlashAttribute("errorMessage", "퀴즈 세트의 구성이 수정되어 진행 내역이 초기화되었습니다. 처음부터 다시 시작해 주세요.");
            return "redirect:/quizlist/detail/" + id;
        }

        boolean isCorrect = quizService.checkAnswer(currentQuiz, quizAnswerForm.getAnswer());
        quizService.saveAttempt(currentQuiz, isCorrect, quizAnswerForm.getAnswer());

        int correct = (Integer) session.getAttribute(correctKey);
        if (isCorrect) correct++;
        
        int nextStep = step + 1;

        if (nextStep >= sequence.size()) {
            QuizListAttempt attempt = quizListService.saveListAttempt(quizList, correct, sequence.size());
            
            session.removeAttribute(stepKey);
            session.removeAttribute(correctKey);
            session.removeAttribute(sequenceKey);
            
            redirectAttributes.addFlashAttribute("listAttemptId", attempt.getId());
            return "redirect:/quizlist/result/" + id;
        }

        session.setAttribute(stepKey, nextStep);
        session.setAttribute(correctKey, correct);
        return "redirect:/quizlist/solve/" + id + "?step=" + nextStep;
    }

    @GetMapping("/result/{id}")
    public String resultList(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        if (!model.containsAttribute("listAttemptId")) {
            redirectAttributes.addFlashAttribute("errorMessage", "정상적인 경로로 퀴즈 세트를 완료해주세요.");
            return "redirect:/quizlist/detail/" + id;
        }

        Long attemptId = (Long) model.getAttribute("listAttemptId");
        QuizListAttempt attempt = quizListService.getListAttempt(attemptId);
        QuizList quizList = quizListService.getQuizList(id);
        
        double score = attempt.getTotalCount() > 0 ? attempt.getScoreRatio() * 100 : 0.0;
        double topPercent = quizListService.calculateTopPercent(quizList, attempt.getScoreRatio());
        
        model.addAttribute("quizList", quizList);
        model.addAttribute("correct", attempt.getCorrectCount());
        model.addAttribute("total", attempt.getTotalCount());
        model.addAttribute("score", Math.round(score * 10) / 10.0);
        model.addAttribute("topPercent", topPercent); 
        
        return "quiz_list_result";
    }
}