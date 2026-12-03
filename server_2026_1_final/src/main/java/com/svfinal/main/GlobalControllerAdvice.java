package com.svfinal.main;

import java.security.Principal;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.svfinal.main.user.SiteUserService;

import lombok.RequiredArgsConstructor;

/**
 * 모든 컨트롤러에서 공통으로 사용되는 데이터를 뷰(Model)에 전달하는 글로벌 어드바이스 클래스입니다.
 */
@RequiredArgsConstructor
@ControllerAdvice
public class GlobalControllerAdvice {

    private final SiteUserService siteUserService;

    /**
     * 네비게이션 바(navbar) 등 모든 뷰에서 닉네임(${nickname})을 출력할 수 있도록 전역으로 모델에 추가합니다.
     */
    @ModelAttribute("nickname")
    public String getNickname(Principal principal) {
        if (principal != null) {
            try {
                return siteUserService.getUser(principal.getName()).getNickname();
            } catch (Exception e) {
                return null;
            }
        }
        return null;
    }
}