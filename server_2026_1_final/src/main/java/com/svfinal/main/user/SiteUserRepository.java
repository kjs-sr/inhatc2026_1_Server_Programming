package com.svfinal.main.user;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SiteUserRepository extends JpaRepository<SiteUser, Long>{
    Optional<SiteUser> findByUserid(String userid);
    Optional<SiteUser> findByNickname(String nickname);
    
    // 검색과 페이징을 위한 메서드 추가
    Page<SiteUser> findByUseridContainingOrNicknameContaining(String userid, String nickname, Pageable pageable);
}