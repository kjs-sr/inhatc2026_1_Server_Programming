package com.svfinal.main.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.data.domain.Page;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.ServletException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.security.Principal;

import com.svfinal.main.quiz.Quiz;
import com.svfinal.main.quiz.QuizService;
import com.svfinal.main.quiz.QuizList;
import com.svfinal.main.quiz.QuizListService;

/**
 * 로그인 및 가입 요청 처리를 매핑하는 컨트롤러 클래스입니다.
 * 가입 시 아이디와 닉네임의 중복 여부를 검사하는 유효성 검증 로직이 보완되었습니다.
 */
@RequiredArgsConstructor
@Controller
@RequestMapping("/user")
public class SiteUserController {

    private final SiteUserService siteUserService;
    private final QuizService quizService;
    private final QuizListService quizListService;

    /**
     * 회원 가입 페이지 매핑
     */
    @GetMapping("/signup")
    public String signup(UserCreateForm userCreateForm) {
        return "signup_form";
    }

    /**
     * 회원 가입 유효성 검증 및 등록 처리 (원본 로직 완벽 유지)
     */
    @PostMapping("/signup")
    public String signup(@Valid UserCreateForm userCreateForm, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "signup_form";
        }

        // 비밀번호와 비밀번호 확인 필드의 불일치성 검증
        if (!userCreateForm.getPassword1().equals(userCreateForm.getPassword2())) {
            bindingResult.rejectValue("password2", "passwordInCorrect", 
                    "두 비밀번호가 서로 일치하지 않습니다.");
            return "signup_form";
        }

        // 아이디 중복 검증
        if (siteUserService.existsByUserid(userCreateForm.getUserid())) {
            bindingResult.rejectValue("userid", "useridDuplicate", "이미 등록된 사용자 아이디입니다.");
            return "signup_form";
        }

        // 닉네임 중복 검증
        if (siteUserService.existsByNickname(userCreateForm.getNickname())) {
            bindingResult.rejectValue("nickname", "nicknameDuplicate", "이미 등록된 닉네임입니다.");
            return "signup_form";
        }

        try {
            siteUserService.create(
                userCreateForm.getUserid(), 
                userCreateForm.getPassword1(), 
                userCreateForm.getNickname()
            );
        } catch(Exception e) {
            e.printStackTrace();
            bindingResult.reject("signupFailed", "회원가입 처리 중 오류가 발생했습니다.");
            return "signup_form";
        }

        return "redirect:/user/signin";
    }

    /**
     * 로그인 페이지 매핑
     */
    @GetMapping("/signin")
    public String signin() {
        return "signin_form";
    }

    /**
     * 마이페이지 메인 라우팅 (계정, 퀴즈, 세트 관리 탭 및 페이징/검색 처리)
     */
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/mypage")
    public String mypage(Model model, Principal principal,
                         @RequestParam(value = "tab", defaultValue = "account") String tab,
                         @RequestParam(value = "quizPage", defaultValue = "0") int quizPage,
                         @RequestParam(value = "listPage", defaultValue = "0") int listPage,
                         @RequestParam(value = "quizKw", defaultValue = "") String quizKw,
                         @RequestParam(value = "listKw", defaultValue = "") String listKw) {
        
        SiteUser user = siteUserService.getUser(principal.getName());
        
        // 단일 퀴즈 및 퀴즈 세트 페이징 조회
        Page<Quiz> pagingQuiz = quizService.getListByAuthor(user, quizPage, quizKw);
        Page<QuizList> pagingQuizList = quizListService.getListByAuthor(user, listPage, listKw);

        model.addAttribute("activeTab", tab);
        model.addAttribute("quizPage", pagingQuiz);
        model.addAttribute("listPage", pagingQuizList);
        model.addAttribute("quizKw", quizKw);
        model.addAttribute("listKw", listKw);

        return "mypage";
    }

    /**
     * 닉네임 변경 요청 처리 (중복 방어 로직 추가)
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/update/nickname")
    public String updateNickname(@RequestParam("newNickname") String newNickname, Principal principal, RedirectAttributes redirectAttributes) {
        SiteUser currentUser = siteUserService.getUser(principal.getName());
        
        // 1. 현재 닉네임과 동일한지 확인
        if (currentUser.getNickname().equals(newNickname)) {
            redirectAttributes.addFlashAttribute("nicknameError", "현재 사용 중인 닉네임과 동일합니다.");
            return "redirect:/user/mypage?tab=account";
        }
        
        // 2. 다른 유저가 사용 중인 닉네임인지 중복 검사
        if (siteUserService.existsByNickname(newNickname)) {
            redirectAttributes.addFlashAttribute("nicknameError", "이미 사용 중인 닉네임입니다. 다른 닉네임을 입력해 주세요.");
            return "redirect:/user/mypage?tab=account";
        }
        
        // 3. 검증 통과 시 닉네임 업데이트
        siteUserService.updateNickname(principal.getName(), newNickname);
        redirectAttributes.addFlashAttribute("nicknameSuccess", "닉네임이 성공적으로 변경되었습니다.");
        
        return "redirect:/user/mypage?tab=account";
    }

    /**
     * 비밀번호 변경 요청 처리 (성공/에러 메시지 추가)
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/update/password")
    public String updatePassword(@RequestParam("oldPassword") String oldPassword, 
                                 @RequestParam("newPassword") String newPassword, 
                                 Principal principal, RedirectAttributes redirectAttributes) {
        try {
            siteUserService.updatePassword(principal.getName(), oldPassword, newPassword);
            redirectAttributes.addFlashAttribute("passwordSuccess", "비밀번호가 안전하게 변경되었습니다.");
        } catch (IllegalArgumentException e) {
            // 비밀번호 불일치 시 에러 메시지를 뷰로 전달합니다.
            redirectAttributes.addFlashAttribute("passwordError", "기존 비밀번호가 일치하지 않습니다.");
        }
        return "redirect:/user/mypage?tab=account";
    }

    /**
     * 회원 탈퇴 요청 처리
     */
    @PreAuthorize("isAuthenticated()")
    @PostMapping("/delete")
    public String deleteUser(Principal principal, HttpServletRequest request) {
        siteUserService.deleteUser(principal.getName());
        try {
            request.logout(); // 탈퇴 후 세션 강제 종료
        } catch (ServletException e) {
            e.printStackTrace();
        }
        return "redirect:/";
    }
}