package com.svfinal.main;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.data.domain.Page;

import com.svfinal.main.quiz.Quiz;
import com.svfinal.main.quiz.QuizService;
import com.svfinal.main.quiz.QuizList;
import com.svfinal.main.quiz.QuizListService;
import com.svfinal.main.user.SiteUserService;

import lombok.RequiredArgsConstructor;
import java.util.List;
import java.security.Principal;

@RequiredArgsConstructor
@Controller
public class MainController {
    
    private final QuizService quizService;
    private final QuizListService quizListService;
    private final SiteUserService siteUserService; // 닉네임 조회를 위한 서비스 추가

    @GetMapping("/")
    public String root(Model model, 
                       Principal principal,
                       @RequestParam(value = "quizPage", defaultValue = "0") int quizPage,
                       @RequestParam(value = "kw", defaultValue = "") String kw,
                       @RequestParam(value = "tab", defaultValue = "lists") String tab) {
        
        // 1. 로그인한 유저가 있다면 닉네임을 모델에 담아 줍니다.
        if (principal != null) {
            try {
                String nickname = this.siteUserService.getUser(principal.getName()).getNickname();
                model.addAttribute("nickname", nickname);
            } catch (Exception e) {
                // 유저 정보 조회 실패 시 로그 출력 혹은 무시
            }
        }

        // 2. 단일 퀴즈 탭 페이징 데이터 (검색어 포함, 1페이지당 10개씩)
        Page<Quiz> pagingQuiz = quizService.getList(quizPage, kw);
        
        // 3. 퀴즈 세트 탭 데이터 (검색어가 반영되며 숨김 처리된 퀴즈 세트는 필터링 됨)
        List<QuizList> quizLists = quizListService.getPublicLists(kw);
        
        // 4. HTML 템플릿으로 데이터 전달
        model.addAttribute("quizzes", pagingQuiz); // HTML 페이징 구조와 일치하도록 quizzes로 변경
        model.addAttribute("quizLists", quizLists);
        model.addAttribute("kw", kw);
        model.addAttribute("activeTab", tab); // html에서 activeTab을 참조하므로 탭 변수명도 보정
        
        return "main";
    }
}