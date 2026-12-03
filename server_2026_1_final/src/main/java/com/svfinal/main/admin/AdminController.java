package com.svfinal.main.admin;

import com.svfinal.main.user.SiteUserService;
import com.svfinal.main.user.SiteUser;
import com.svfinal.main.quiz.Quiz;
import com.svfinal.main.quiz.QuizList;
import com.svfinal.main.quiz.QuizService;
import com.svfinal.main.quiz.QuizListService;
import com.svfinal.main.comment.Comment;
import com.svfinal.main.comment.CommentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RequiredArgsConstructor
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final SiteUserService siteUserService;
    private final QuizService quizService;
    private final QuizListService quizListService;
    private final CommentService commentService; // 댓글 서비스 연동

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(value = "tab", defaultValue = "users") String tab, 
                            @RequestParam(value = "page", defaultValue = "0") int page,
                            @RequestParam(value = "kw", defaultValue = "") String kw,
                            Model model) {
        model.addAttribute("activeTab", tab);
        model.addAttribute("kw", kw);
        
        // 탭에 따라 알맞은 페이징 데이터를 모델에 담습니다. (누락되었던 부분 복구)
        if ("users".equals(tab)) {
            Page<SiteUser> paging = this.siteUserService.getList(page, kw);
            model.addAttribute("paging", paging);
        } else if ("quizzes".equals(tab)) {
            Page<Quiz> quizPaging = this.quizService.getAdminList(page, kw);
            model.addAttribute("quizPaging", quizPaging);
        } else if ("quizlists".equals(tab)) {
            Page<QuizList> listPaging = this.quizListService.getAdminList(page, kw);
            model.addAttribute("listPaging", listPaging);
        } else if ("comments".equals(tab)) {
            Page<Comment> commentPaging = this.commentService.getAdminList(page, kw);
            model.addAttribute("commentPaging", commentPaging);
        }
        
        return "admin_dashboard";
    }

    @PostMapping("/user/suspend")
    public String suspendUser(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            SiteUser user = siteUserService.getUserById(id);
            boolean wasSuspended = user.isSuspended(); 
            
            siteUserService.toggleSuspend(id);
            
            if (!wasSuspended) {
                quizService.hideAllByUser(user);
                quizListService.hideAllByUser(user); 
                redirectAttributes.addFlashAttribute("successMessage", user.getNickname() + "님의 계정을 제재하고, 작성된 퀴즈와 세트를 모두 숨김 처리했습니다.");
            } else {
                redirectAttributes.addFlashAttribute("successMessage", user.getNickname() + "님의 계정 제재가 성공적으로 해제되었습니다.");
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/dashboard?tab=users";
    }

    @PostMapping("/quiz/hide")
    public String hideQuiz(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        quizService.toggleHidden(id);
        redirectAttributes.addFlashAttribute("successMessage", "단일 퀴즈의 표시 상태가 변경되었습니다.");
        return "redirect:/admin/dashboard?tab=quizzes";
    }

    @PostMapping("/quiz/delete")
    public String deleteQuiz(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        quizService.deleteQuiz(id);
        redirectAttributes.addFlashAttribute("successMessage", "단일 퀴즈가 완전히 삭제되었습니다.");
        return "redirect:/admin/dashboard?tab=quizzes";
    }

    @PostMapping("/quizlist/hide")
    public String hideQuizList(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        quizListService.toggleHidden(id);
        redirectAttributes.addFlashAttribute("successMessage", "퀴즈 세트의 표시 상태가 변경되었습니다.");
        return "redirect:/admin/dashboard?tab=quizlists";
    }

    @PostMapping("/quizlist/delete")
    public String deleteQuizList(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        quizListService.deleteQuizList(id);
        redirectAttributes.addFlashAttribute("successMessage", "퀴즈 세트가 완전히 삭제되었습니다.");
        return "redirect:/admin/dashboard?tab=quizlists";
    }

    // ====== 댓글 관리 ======
    @PostMapping("/comment/delete")
    public String deleteComment(@RequestParam("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Comment comment = commentService.getComment(id);
            commentService.delete(comment);
            redirectAttributes.addFlashAttribute("successMessage", "부적절한 댓글이 성공적으로 강제 삭제되었습니다.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/admin/dashboard?tab=comments";
    }
}