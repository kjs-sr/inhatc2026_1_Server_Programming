package com.svfinal.main.user;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/**
 * 회원 등록, 조회, 정보 변경 및 관리자 제재 기능을 담당하는 서비스 클래스입니다.
 */
@RequiredArgsConstructor
@Service
public class SiteUserService {

    private final SiteUserRepository siteUserRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * 새로운 사용자를 데이터베이스에 등록합니다.
     */
    public SiteUser create(String userid, String password, String nickname) {
        SiteUser user = new SiteUser();
        user.setUserid(userid);
        user.setNickname(nickname);
        // 패스워드 암호화 처리 후 저장
        user.setPassword(passwordEncoder.encode(password));
        // 관리자 제재 상태 초기값 설정 (false)
        user.setSuspended(false);
        this.siteUserRepository.save(user);
        return user;
    }

    /**
     * 아이디 중복 여부를 조회합니다.
     */
    public boolean existsByUserid(String userid) {
        return this.siteUserRepository.findByUserid(userid).isPresent();
    }

    /**
     * 닉네임 중복 여부를 조회합니다.
     */
    public boolean existsByNickname(String nickname) {
        return this.siteUserRepository.findByNickname(nickname).isPresent();
    }

    /**
     * 사용자 정보 객체를 가져옵니다.
     */
    public SiteUser getUser(String userid) {
        return this.siteUserRepository.findByUserid(userid)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }

    /**
     * [신규] 관리자 컨트롤러 등에서 ID(Long) 기준으로 사용자를 가져옵니다.
     */
    public SiteUser getUserById(Long id) {
        return this.siteUserRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
    }

    /**
     * 닉네임을 변경합니다.
     */
    public void updateNickname(String userid, String newNickname) {
        SiteUser user = getUser(userid);
        user.setNickname(newNickname);
        siteUserRepository.save(user);
    }

    /**
     * 비밀번호를 검증하고 새 비밀번호로 변경합니다.
     */
    public void updatePassword(String userid, String oldPassword, String newPassword) {
        SiteUser user = getUser(userid);
        if (passwordEncoder.matches(oldPassword, user.getPassword())) {
            user.setPassword(passwordEncoder.encode(newPassword));
            siteUserRepository.save(user);
        } else {
            throw new IllegalArgumentException("기존 비밀번호가 일치하지 않습니다.");
        }
    }

    /**
     * 관리자 대시보드용 사용자 페이징 조회 메서드
     */
    public Page<SiteUser> getList(int page, String kw) {
        Pageable pageable = PageRequest.of(page, 10);
        if (kw != null && !kw.isEmpty()) {
            return this.siteUserRepository.findByUseridContainingOrNicknameContaining(kw, kw, pageable);
        }
        return this.siteUserRepository.findAll(pageable);
    }

    /**
     * 관리자: 특정 사용자의 제재 상태를 토글(반전)합니다.
     * 관리자 권한 계정은 제재할 수 없습니다.
     */
    public void toggleSuspend(Long id) {
        SiteUser user = this.getUserById(id);

        if ("admin".equals(user.getUserid())) {
            throw new IllegalArgumentException("관리자 계정은 제재할 수 없습니다.");
        }

        user.setSuspended(!user.isSuspended());
        this.siteUserRepository.save(user);
    }

    /**
     * 회원 탈퇴/삭제 처리. 관리자 계정은 삭제 불가.
     */
    public void deleteUser(String userid) {
        if ("admin".equals(userid)) {
            throw new IllegalArgumentException("관리자 계정은 제재할 수 없습니다.");
        }
        SiteUser user = getUser(userid);
        this.siteUserRepository.delete(user);
    }
}